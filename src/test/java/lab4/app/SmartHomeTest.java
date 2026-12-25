package lab4.app;

import lab4.api.Command;
import lab4.api.DeviceEvent.StateChanged;
import lab4.control.DoorLock;
import lab4.control.TargetCommand;
import lab4.core.DeviceManager;
import lab4.core.SwitchDevice;
import lab4.scene.SceneBuilder;
import lab4.vendor.CurtainAdapter;
import lab4.vendor.TvAdapter;
import lab4.vendor.VendorCurtain;
import lab4.vendor.VendorTv;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import static java.nio.charset.StandardCharsets.UTF_8;
import static lab4.api.Operation.CLOSE;
import static lab4.api.Operation.OFF;
import static lab4.api.Operation.ON;
import static lab4.api.Operation.OPEN;
import static lab4.api.Operation.UNLOCK;
import static lab4.app.HomeSetup.AIR_CONDITIONER;
import static lab4.app.HomeSetup.ALARM;
import static lab4.app.HomeSetup.BEDROOM_LIGHT;
import static lab4.app.HomeSetup.CURTAIN;
import static lab4.app.HomeSetup.DOOR_LOCK;
import static lab4.app.HomeSetup.MAIN_LIGHT;
import static lab4.app.HomeSetup.TV;
import static lab4.app.HomeSetup.WALL_LIGHT;

public final class SmartHomeTest {
    private static final PrintStream QUIET = new PrintStream(OutputStream.nullOutputStream(), true, UTF_8);

    private SmartHomeTest() {
    }

    public static void main(String[] args) {
        deviceLifecycle();
        vendorAdapters();
        groups();
        presets();
        sceneReplacement();
        temperatureNotification();
        ruleReplacement();
        demo();
    }

    private static void deviceLifecycle() {
        var manager = new DeviceManager();
        var light = new SwitchDevice(MAIN_LIGHT, ignored -> {});
        var air = new SwitchDevice(AIR_CONDITIONER, ignored -> {});
        manager.register(light);
        manager.register(air);
        check(manager.status(MAIN_LIGHT).ready() && manager.status(AIR_CONDITIONER).ready(), "设备应就绪");
        manager.control(MAIN_LIGHT, ON);
        manager.control(AIR_CONDITIONER, ON);
        check(light.isOn() && air.isOn(), "应能通过各自 ID 打开灯和空调");

        var duplicate = new SwitchDevice(MAIN_LIGHT, ignored -> {});
        expectThrows(IllegalArgumentException.class, () -> manager.register(duplicate));
        check(manager.find(MAIN_LIGHT) == light && !duplicate.status().ready(), "应保留原设备");
        var offline = new CurtainAdapter("offline", new VendorCurtain(false), ignored -> {});
        expectThrows(IllegalStateException.class, () -> manager.register(offline));
        expectThrows(NoSuchElementException.class, () -> manager.find("offline"));
        expectThrows(IllegalArgumentException.class, () -> manager.control(MAIN_LIGHT, CLOSE));
        manager.restart(MAIN_LIGHT);
        check(!light.isOn() && manager.status(MAIN_LIGHT).ready(), "重启后灯应恢复默认状态并就绪");
        manager.control(MAIN_LIGHT, ON);
        check(light.isOn() && manager.devices().size() == 2, "重启后应保留 ID 和登记数量");
        System.out.println("PASS 设备注册、查询、自检失败、重复 ID、控制与重启");
    }

    private static void vendorAdapters() {
        var manager = new DeviceManager();
        var curtain = new VendorCurtain(true);
        var tv = new VendorTv(true);
        manager.register(new CurtainAdapter(CURTAIN, curtain, ignored -> {}));
        manager.register(new TvAdapter(TV, tv, ignored -> {}));
        manager.control(CURTAIN, OPEN);
        check(curtain.position() == 100, "开启操作应转换为厂商窗帘位置 100");
        manager.control(CURTAIN, CLOSE);
        manager.control(TV, ON);
        check(curtain.position() == 0 && tv.powered(), "厂商设备应收到关闭窗帘和开启电视的操作");
        checkState(manager, CURTAIN, "关闭");
        checkState(manager, TV, "开启");
        System.out.println("PASS 两家厂商设备的接入、控制和状态回读");
    }

    private static void groups() {
        var home = new HomeSetup(QUIET);
        check(home.rooms.size() == 4, "应配置客厅、卧室、书房和厨房");
        home.devices.control(MAIN_LIGHT, ON);
        home.devices.control(WALL_LIGHT, ON);
        home.devices.control(BEDROOM_LIGHT, ON);
        home.livingLights.apply(OFF);
        checkState(home.devices, MAIN_LIGHT, "关闭");
        checkState(home.devices, WALL_LIGHT, "关闭");
        checkState(home.devices, BEDROOM_LIGHT, "开启");
        home.rooms.getFirst().apply(OPEN);
        checkState(home.devices, CURTAIN, "打开");
        checkState(home.devices, MAIN_LIGHT, "关闭");
        System.out.println("PASS 房间、设备组与子组控制，组外设备保持原状态");
    }

    private static void presets() {
        var home = new HomeSetup(QUIET);
        home.scenes.activate("日间");
        checkLivingRoom(home, "开启", "打开", "关闭");
        home.scenes.activate("观影");
        checkLivingRoom(home, "关闭", "关闭", "开启");
        home.scenes.activate("睡眠");
        checkLivingRoom(home, "关闭", "关闭", "关闭");
        home.scenes.activate("日间");
        home.devices.control(TV, ON);
        home.devices.control(AIR_CONDITIONER, ON);
        home.devices.control(DOOR_LOCK, UNLOCK);
        home.scenes.activate("离家");
        checkState(home.devices, AIR_CONDITIONER, "关闭");
        checkState(home.devices, DOOR_LOCK, "已上锁");
        checkLivingRoom(home, "关闭", "关闭", "关闭");
        var lock = (DoorLock) home.devices.find(DOOR_LOCK);
        home.devices.restart(DOOR_LOCK);
        check(lock.isLocked(), "重启门锁不应解除离家场景的锁定");
        expectThrows(IllegalArgumentException.class, () -> home.devices.control(DOOR_LOCK, OFF));
        check(lock.isLocked(), "门锁不是可断电解锁的普通开关");
        System.out.println("PASS 日间、观影、睡眠和离家四种预设");
    }

    private static void sceneReplacement() {
        var home = new HomeSetup(QUIET);
        var lightsOn = new TargetCommand(home.livingLights, ON);
        var openCurtain = new TargetCommand(home.devices.find(CURTAIN), OPEN);

        home.scenes.activate("观影");
        home.scenes.put(new SceneBuilder("暂停观影").add(lightsOn).add(openCurtain).build());
        home.scenes.activate("暂停观影");
        checkLivingRoom(home, "开启", "打开", "开启");
        home.scenes.activate("观影");
        home.scenes.put(new SceneBuilder("暂停观影").add(lightsOn).build());
        home.scenes.activate("暂停观影");
        checkLivingRoom(home, "开启", "关闭", "开启");
        check(home.scenes.names().size() == 5, "替换不应增加场景数量");
        home.scenes.put(new SceneBuilder("  暂停观影  ").add(openCurtain).build());
        check(home.scenes.names().size() == 5, "忽略名称两端空白后仍应替换原场景");
        checkLivingRoom(home, "开启", "关闭", "开启");
        home.scenes.activate(" 暂停观影 ");
        checkLivingRoom(home, "开启", "打开", "开启");
        expectThrows(NoSuchElementException.class, () -> home.scenes.activate("不存在"));
        checkLivingRoom(home, "开启", "打开", "开启");
        sceneCommands();
        System.out.println("PASS 新增及同名替换场景");
    }

    private static void sceneCommands() {
        expectThrows(IllegalArgumentException.class, () -> new SceneBuilder("  "));
        expectThrows(IllegalStateException.class, () -> new SceneBuilder("空").build());
        var log = new ArrayList<Integer>();
        var builder = new SceneBuilder("顺序").add(() -> log.add(1)).add(() -> log.add(2));
        Command snapshot = builder.build();
        builder.add(() -> log.add(3));
        check(log.isEmpty(), "建造场景不执行命令");
        snapshot.execute();
        snapshot.execute();
        check(log.equals(List.of(1, 2, 1, 2)), "命令可重复执行，且不受建造者追加操作影响");

        log.clear();
        var failing = new SceneBuilder("故障").add(() -> log.add(1))
                .add(() -> { throw new IllegalStateException("设备断线"); })
                .add(() -> log.add(3)).build();
        expectThrows(IllegalStateException.class, failing::execute);
        check(log.equals(List.of(1)), "出错后应停止，已经执行的命令不回滚");
    }

    private static void temperatureNotification() {
        var messages = new ByteArrayOutputStream();
        var home = new HomeSetup(new PrintStream(messages, true, UTF_8));
        var events = new ArrayList<StateChanged>();
        home.events.subscribe(event -> {
            if (event instanceof StateChanged state && AIR_CONDITIONER.equals(state.deviceId())) {
                events.add(state);
            }
        });

        home.sensor.report(27, 50);
        home.sensor.report(28, 50);
        checkState(home.devices, AIR_CONDITIONER, "关闭");
        check(messages.size() == 0 && events.isEmpty(), "未达到触发条件，不应提醒或开空调");
        home.sensor.report(29, 50);
        checkState(home.devices, AIR_CONDITIONER, "开启");
        home.sensor.report(30, 50);
        home.sensor.report(30, 50);
        check(messages.toString(UTF_8).lines().count() == 1, "持续高温只提醒一次");
        check(events.size() == 1 && "开启".equals(events.getFirst().current().state()), "空调只开启一次");

        home.sensor.report(28, 50);
        home.devices.control(AIR_CONDITIONER, OFF);
        home.sensor.report(29, 50);
        checkState(home.devices, AIR_CONDITIONER, "开启");
        check(messages.toString(UTF_8).lines().count() == 2, "温度回落后应允许再次触发");
        System.out.println("PASS 28℃ 边界、首次越界、持续高温和回落后重触发");
    }

    private static void ruleReplacement() {
        var home = new HomeSetup(QUIET);
        home.configureAlarm(32);
        home.sensor.report(27, 50);
        home.sensor.report(33, 50);
        checkState(home.devices, ALARM, "报警");
        home.configureAlarm(35);
        home.devices.control(ALARM, OFF);
        home.sensor.report(27, 50);
        home.sensor.report(33, 50);
        checkState(home.devices, ALARM, "静音");
        home.sensor.report(36, 50);
        checkState(home.devices, ALARM, "报警");
        System.out.println("PASS 新增报警规则并用原 ID 替换阈值");
    }

    private static void demo() {
        var output = new ByteArrayOutputStream();
        SmartHomeDemo.run(new PrintStream(output, true, UTF_8));
        String transcript = output.toString(UTF_8);
        int movie = transcript.indexOf("观影 主灯 关闭，壁灯 关闭，窗帘 关闭，电视 开启");
        int warming = transcript.indexOf("客厅传感器上报 29℃");
        int cooling = transcript.indexOf("状态变化 living-air-conditioner 关闭 → 开启");
        check(movie >= 0 && warming > movie && cooling > warming, "一次演示应依次完成观影切换和温控");
        check(transcript.lines().filter(line -> line.startsWith("高温提醒")).count() == 1, "演示应提醒一次");
        System.out.println("PASS 同一演示入口完成观影场景和温控联动");
    }

    private static void checkLivingRoom(HomeSetup home, String light, String curtain, String tv) {
        checkState(home.devices, MAIN_LIGHT, light);
        checkState(home.devices, WALL_LIGHT, light);
        checkState(home.devices, CURTAIN, curtain);
        checkState(home.devices, TV, tv);
    }

    private static void checkState(DeviceManager manager, String id, String expected) {
        String actual = manager.status(id).state();
        check(expected.equals(actual), id + " 预期 " + expected + "，实际 " + actual);
    }

    private static void expectThrows(Class<? extends RuntimeException> type, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException ex) {
            if (type.isInstance(ex)) {
                return;
            }
            throw new AssertionError("异常类型与预期不符", ex);
        }
        throw new AssertionError("预期抛出 " + type.getSimpleName());
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
