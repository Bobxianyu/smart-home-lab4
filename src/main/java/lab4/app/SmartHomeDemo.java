package lab4.app;

import lab4.api.DeviceEvent.StateChanged;
import lab4.control.TargetCommand;
import lab4.scene.SceneBuilder;
import lab4.space.DeviceGroup;

import java.io.PrintStream;

import static lab4.api.Operation.OFF;
import static lab4.api.Operation.ON;
import static lab4.api.Operation.OPEN;
import static lab4.app.HomeSetup.AIR_CONDITIONER;
import static lab4.app.HomeSetup.ALARM;
import static lab4.app.HomeSetup.CURTAIN;
import static lab4.app.HomeSetup.DOOR_LOCK;
import static lab4.app.HomeSetup.MAIN_LIGHT;
import static lab4.app.HomeSetup.TV;
import static lab4.app.HomeSetup.WALL_LIGHT;

public final class SmartHomeDemo {
    private SmartHomeDemo() {
    }

    public static void main(String[] args) {
        run(System.out);
    }

    static void run(PrintStream output) {
        var home = new HomeSetup(output);
        output.println("智能家居控制系统");
        output.println("已注册 " + home.devices.devices().size() + " 台设备");
        output.println("房间 " + home.rooms.stream().map(DeviceGroup::id).toList());

        output.println("重启客厅主灯");
        home.devices.restart(MAIN_LIGHT);
        output.println("重启结果 " + (home.devices.status(MAIN_LIGHT).ready() ? "就绪" : "未就绪"));

        home.scenes.activate("日间");
        showLivingRoom(output, home, "日间");
        home.scenes.activate("观影");
        showLivingRoom(output, home, "观影");

        home.events.subscribe(event -> {
            if (event instanceof StateChanged state) {
                output.println("状态变化 " + state.deviceId() + " "
                        + state.previous().state() + " → " + state.current().state());
            }
        });
        for (int temperature : new int[]{27, 28, 29, 30}) {
            output.println("客厅传感器上报 " + temperature + "℃ / 50%");
            home.sensor.report(temperature, 50);
            output.println("空调 " + home.devices.status(AIR_CONDITIONER).state());
        }

        home.configureAlarm(32);
        home.sensor.report(33, 50);
        output.println("阈值 32℃，上报 33℃，报警器 " + home.devices.status(ALARM).state());
        home.configureAlarm(35);
        home.devices.control(ALARM, OFF);
        home.sensor.report(30, 50);
        home.sensor.report(33, 50);
        output.println("阈值 35℃，上报 33℃，报警器 " + home.devices.status(ALARM).state());
        home.sensor.report(36, 50);
        output.println("阈值 35℃，上报 36℃，报警器 " + home.devices.status(ALARM).state());

        home.scenes.put(new SceneBuilder("暂停观影")
                .add(new TargetCommand(home.livingLights, ON))
                .add(new TargetCommand(home.devices.find(CURTAIN), OPEN))
                .build());
        home.scenes.activate("暂停观影");
        showLivingRoom(output, home, "暂停观影");
        home.scenes.activate("睡眠");
        showLivingRoom(output, home, "睡眠");
        home.scenes.activate("离家");
        output.println("离家 空调 " + home.devices.status(AIR_CONDITIONER).state()
                + "，门锁 " + home.devices.status(DOOR_LOCK).state());
    }

    private static void showLivingRoom(PrintStream output, HomeSetup home, String scene) {
        output.println(scene + " 主灯 " + home.devices.status(MAIN_LIGHT).state()
                + "，壁灯 " + home.devices.status(WALL_LIGHT).state()
                + "，窗帘 " + home.devices.status(CURTAIN).state()
                + "，电视 " + home.devices.status(TV).state());
    }
}
