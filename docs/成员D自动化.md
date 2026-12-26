# 实验四 · D 模块增量说明

基于 main 的 7eb29c5。仓库已有传感器、报警器、事件总线、控制台通知、温度条件、规则和规则引擎。原有实现归入小组基线。本次增加湿度条件、规则查询与删除、取消订阅和独立联动测试。

## 在 IDEA 验证

运行 lab4.automation.AutomationIncrementTest.main 验证扩展，再运行 lab4.app.SmartHomeTest 回归原有 8 组。PowerShell 下执行 ./run.ps1 -Test 会依次运行两者。若要在默认演示中开启湿度规则，可在 HomeSetup 初始化传感器与报警器后注册下方规则，另设独立演示步骤，避免温度报警与湿度报警共用报警器时相互干扰。示例沿用 HomeSetup 的常量和变量，新增类需导入。
~~~java
rules.put(new AutomationRule("humidity", new HumidityThreshold(SENSOR, 75),
        new TargetCommand(devices.find(ALARM), ON)));
~~~

## D 模块 UML 类图

~~~mermaid
classDiagram
class EventBus {
  +unsubscribe(Consumer listener) boolean
  +subscribe(Consumer listener)
  +publish(DeviceEvent event)
}
class Consumer {
  <<interface>>
  +accept(DeviceEvent event)
}
class RuleEngine {
  +find(String id) Optional
  +remove(String id) boolean
  +put(AutomationRule rule)
  +accept(DeviceEvent event)
}
class ConsoleNotifier {
  +accept(DeviceEvent event)
}
class AutomationRule {
  +String id
  ~handle(DeviceEvent event)
}
class Predicate {
  <<interface>>
  +test(DeviceEvent event) boolean
}
class Command {
  <<interface>>
  +execute()
}
class TemperatureHumiditySensor {
  +report(double temperature, double humidity)
}
class Alarm {
  #workingState() String
}
TemperatureHumiditySensor --|> AbstractDevice
Alarm --|> SwitchDevice
TemperatureHumiditySensor ..> DeviceEvent : ReadingChanged
EventBus ..> DeviceEvent
EventBus o-- "0..*" Consumer : listeners
Consumer <|.. RuleEngine
Consumer <|.. ConsoleNotifier
RuleEngine o-- "0..*" AutomationRule : rules
AutomationRule --> Predicate : condition
ConsoleNotifier --> Predicate : condition
Predicate <|.. TemperatureThreshold
Predicate <|.. HumidityThreshold
AutomationRule --> Command : action
Command <|.. TargetCommand
TargetCommand --> ControlTarget
ControlTarget <|-- Device
Device <|.. AbstractDevice
AbstractDevice <|-- SwitchDevice
~~~

传感器通过构造参数注入的发布回调向 EventBus 投递事件。通知器和规则引擎分别订阅总线，前者输出文字，后者按条件执行命令。湿度扩展示例只配置报警器，不输出额外的湿度通知。

## 验证记录

使用 JDK 21.0.6 编译运行。以下均为本次实测。原测试验证实际设备状态变化，新增测试在执行真实 TargetCommand 前计数，能区分重复下发和状态变化。

|输入与操作|预期|实测|
|---|---|---|
|卧室 35℃，客厅 27→28℃|客厅不触发|命令/提醒累计 0/0|
|客厅 29℃|开机并提醒一次|1/1|
|30℃，湿度 50→70%，再重复同一读数|不重复触发|1/1|
|保持开机，28→29℃|再次越界重新下发|2/2|
|原温度报警规则 32℃，27→33℃，同 ID 改为 35℃并复位，27→33→36℃|报警，复位后静音再报警|SmartHomeTest 原规则替换断言通过|
|湿度阈值 75%，卧室 90%，客厅 75→76%|客厅到 76% 才报警|静音→报警|
|同 ID 改为 85% 后关闭报警器，客厅 70→76→85→86%|至 85% 保持静音，86% 报警|静音→报警，温控计数保持 2/2|
|删除湿度规则再从 70% 升至 90%|报警器保持静音|静音|
|退订规则引擎后升至 36℃|仅通知，不执行命令|累计 3 条提醒，空调关闭、报警器静音|
|重新订阅，移除单独制冷规则，35→36℃|场景联动|空调开启、报警器报警|

## 设计评价

增加湿度条件时复用已有 ReadingChanged、RuleEngine 和 TargetCommand，无需改动 A、B、C 的业务类。替换规则依赖同一个 ID。当前只在新读数到达时评估条件，调低阈值不会立即重算，也不会自动解除已触发的报警。若要自动消警，应分别记录温度和湿度报警来源，两者都恢复后再关闭报警器。
