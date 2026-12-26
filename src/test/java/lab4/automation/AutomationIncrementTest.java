package lab4.automation;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.concurrent.atomic.AtomicInteger;
import static java.nio.charset.StandardCharsets.UTF_8;
import static lab4.api.Operation.ON;
import lab4.control.TargetCommand;
import lab4.core.SwitchDevice;
import lab4.scene.SceneBuilder;
import lab4.scene.SceneCatalog;

public final class AutomationIncrementTest {
    public static void main(String[] args) {
        var bus = new EventBus();
        var rules = new RuleEngine();
        var living = new TemperatureHumiditySensor("living", bus::publish);
        var bedroom = new TemperatureHumiditySensor("bedroom", bus::publish);
        var ac = new SwitchDevice("ac", bus::publish);
        living.initialize();
        bedroom.initialize();
        ac.initialize();
        var high = new TemperatureThreshold("living", 28);
        var log = new ByteArrayOutputStream();
        bus.subscribe(new ConsoleNotifier(high, "高温", new PrintStream(log, true, UTF_8)));
        bus.subscribe(rules);
        var calls = new AtomicInteger();
        var start = new TargetCommand(ac, ON);
        rules.put(new AutomationRule("cooling", high, () -> {
            calls.incrementAndGet();
            start.execute();
        }));
        bedroom.report(35, 50);
        living.report(27, 50);
        living.report(28, 50);
        verify("其他房间与边界", calls, log, 0);
        living.report(29, 50);
        verify("首次越界", calls, log, 1);
        living.report(30, 50);
        living.report(30, 70);
        living.report(30, 70);
        verify("持续高温、仅湿度变化和重复读数", calls, log, 1);
        living.report(28, 70);
        living.report(29, 70);
        verify("保持开机时再次越界", calls, log, 2);
        var alarm = new Alarm("alarm", bus::publish);
        alarm.initialize();
        rules.put(new AutomationRule("humidity", new HumidityThreshold("living", 75),
                new TargetCommand(alarm, ON)));
        bedroom.report(25, 90);
        living.report(29, 75);
        expectAlarm(alarm, "静音");
        living.report(29, 76);
        expectAlarm(alarm, "报警");
        rules.put(new AutomationRule("humidity", new HumidityThreshold("living", 85),
                new TargetCommand(alarm, ON)));
        alarm.apply(lab4.api.Operation.OFF);
        living.report(29, 70);
        living.report(29, 76);
        living.report(29, 85);
        expectAlarm(alarm, "静音");
        living.report(29, 86);
        expectAlarm(alarm, "报警");
        verify("湿度规则替换后温控不重复触发", calls, log, 2);

        check(rules.find("humidity").orElseThrow().condition()
                .equals(new HumidityThreshold("living", 85)), "按 ID 查询替换后的规则");
        check(rules.remove("humidity") && !rules.remove("humidity")
                && rules.find("humidity").isEmpty(), "删除规则及重复删除");
        alarm.apply(lab4.api.Operation.OFF);
        living.report(27, 70);
        living.report(27, 90);
        expectAlarm(alarm, "静音");

        var scenes = new SceneCatalog();
        scenes.put(new SceneBuilder("高温保护")
                .add(start).add(new TargetCommand(alarm, ON)).build());
        rules.put(new AutomationRule("protect", new TemperatureThreshold("living", 35),
                () -> scenes.activate("高温保护")));
        check(bus.unsubscribe(rules) && !bus.unsubscribe(rules), "取消规则引擎订阅");
        ac.apply(lab4.api.Operation.OFF);
        living.report(36, 90);
        check("关闭".equals(ac.status().state()) && "静音".equals(alarm.status().state())
                && log.toString(UTF_8).lines().count() == 3, "退订后通知器仍工作，设备不动作");
        bus.subscribe(rules);
        rules.remove("cooling");
        living.report(35, 90);
        expectAlarm(alarm, "静音");
        living.report(36, 90);
        check("开启".equals(ac.status().state()) && "报警".equals(alarm.status().state()),
                "重新订阅后超过 35℃，场景同时开启空调和报警器");
    }

    private static void check(boolean success, String label) {
        if (!success) throw new AssertionError(label);
        System.out.println("PASS " + label);
    }

    private static void expectAlarm(Alarm alarm, String expected) {
        String actual = alarm.status().state();
        if (!expected.equals(actual)) throw new AssertionError("报警器状态 " + actual);
        System.out.println("PASS 报警器 " + actual);
    }

    private static void verify(String test, AtomicInteger calls, ByteArrayOutputStream log, int expected) {
        long notices = log.toString(UTF_8).lines().count();
        if (calls.get() != expected || notices != expected) {
            throw new AssertionError(test + " 预期各 " + expected + "，实际 " + calls + "/" + notices);
        }
        System.out.println("PASS " + test + " 命令/提醒累计 " + calls + "/" + notices);
    }
}
