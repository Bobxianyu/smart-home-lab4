package lab4.scene;

import lab4.api.ControlTarget;
import lab4.control.DoorLock;
import lab4.control.TargetCommand;

import static lab4.api.Operation.CLOSE;
import static lab4.api.Operation.LOCK;
import static lab4.api.Operation.OFF;
import static lab4.api.Operation.ON;
import static lab4.api.Operation.OPEN;

/** 场景的建造指挥者。使用已登记的接收者，不重复创建设备。 */
public final class DefaultScenes {
    private DefaultScenes() {
    }

    public static void install(SceneCatalog scenes, ControlTarget lights, ControlTarget curtain,
                               ControlTarget tv, ControlTarget airConditioner, DoorLock door) {
        var lightsOn = new TargetCommand(lights, ON);
        var lightsOff = new TargetCommand(lights, OFF);
        var openCurtain = new TargetCommand(curtain, OPEN);
        var closeCurtain = new TargetCommand(curtain, CLOSE);
        var tvOff = new TargetCommand(tv, OFF);

        scenes.put(new SceneBuilder("日间")
                .add(lightsOn).add(openCurtain).add(tvOff).build());
        scenes.put(new SceneBuilder("观影")
                .add(lightsOff).add(closeCurtain).add(new TargetCommand(tv, ON)).build());
        scenes.put(new SceneBuilder("睡眠")
                .add(lightsOff).add(closeCurtain).add(tvOff).build());
        // 先上锁，再关闭空调和客厅设备。门锁只接受 LOCK / UNLOCK。
        scenes.put(new SceneBuilder("离家")
                .add(new TargetCommand(door, LOCK)).add(new TargetCommand(airConditioner, OFF))
                .add(lightsOff).add(closeCurtain).add(tvOff).build());
    }
}
