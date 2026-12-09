package lab4.app;

import lab4.api.Command;
import lab4.api.Device;
import lab4.automation.Alarm;
import lab4.automation.AutomationRule;
import lab4.automation.ConsoleNotifier;
import lab4.automation.EventBus;
import lab4.automation.RuleEngine;
import lab4.automation.TemperatureHumiditySensor;
import lab4.automation.TemperatureThreshold;
import lab4.control.DoorLock;
import lab4.control.TargetCommand;
import lab4.core.DeviceManager;
import lab4.core.SwitchDevice;
import lab4.scene.SceneBuilder;
import lab4.scene.SceneCatalog;
import lab4.space.DeviceGroup;
import lab4.vendor.CurtainAdapter;
import lab4.vendor.TvAdapter;
import lab4.vendor.VendorCurtain;
import lab4.vendor.VendorTv;

import java.io.PrintStream;
import java.util.List;

import static lab4.api.Operation.CLOSE;
import static lab4.api.Operation.LOCK;
import static lab4.api.Operation.OFF;
import static lab4.api.Operation.ON;
import static lab4.api.Operation.OPEN;

final class HomeSetup {
    static final String MAIN_LIGHT = "living-main-light";
    static final String WALL_LIGHT = "living-wall-light";
    static final String BEDROOM_LIGHT = "bedroom-light";
    static final String STUDY_LIGHT = "study-light";
    static final String KITCHEN_LIGHT = "kitchen-light";
    static final String AIR_CONDITIONER = "living-air-conditioner";
    static final String CURTAIN = "living-curtain";
    static final String TV = "living-tv";
    static final String SENSOR = "living-sensor";
    static final String DOOR_LOCK = "door-lock";
    static final String ALARM = "alarm";

    final DeviceManager devices = new DeviceManager();
    final EventBus events = new EventBus();
    final SceneCatalog scenes = new SceneCatalog();
    final TemperatureHumiditySensor sensor;
    final DeviceGroup livingLights;
    final List<DeviceGroup> rooms;
    private final RuleEngine rules = new RuleEngine();

    HomeSetup(PrintStream output) {
        var mainLight = register(new SwitchDevice(MAIN_LIGHT, events::publish));
        var wallLight = register(new SwitchDevice(WALL_LIGHT, events::publish));
        var bedroomLight = register(new SwitchDevice(BEDROOM_LIGHT, events::publish));
        var studyLight = register(new SwitchDevice(STUDY_LIGHT, events::publish));
        var kitchenLight = register(new SwitchDevice(KITCHEN_LIGHT, events::publish));
        var airConditioner = register(new SwitchDevice(AIR_CONDITIONER, events::publish));
        var curtain = register(new CurtainAdapter(CURTAIN, new VendorCurtain(true), events::publish));
        var tv = register(new TvAdapter(TV, new VendorTv(true), events::publish));
        var lock = register(new DoorLock(DOOR_LOCK, events::publish));
        var alarm = register(new Alarm(ALARM, events::publish));
        sensor = register(new TemperatureHumiditySensor(SENSOR, events::publish));

        var sofaLights = new DeviceGroup("沙发区", List.of(wallLight));
        livingLights = new DeviceGroup("客厅灯组", List.of(mainLight, sofaLights));
        rooms = List.of(
                new DeviceGroup("客厅", List.of(livingLights, airConditioner, curtain, tv, sensor)),
                new DeviceGroup("卧室", List.of(bedroomLight)),
                new DeviceGroup("书房", List.of(studyLight)),
                new DeviceGroup("厨房", List.of(kitchenLight, alarm)));

        Command lightsOn = new TargetCommand(livingLights, ON);
        Command lightsOff = new TargetCommand(livingLights, OFF);
        Command openCurtain = new TargetCommand(curtain, OPEN);
        Command closeCurtain = new TargetCommand(curtain, CLOSE);
        Command tvOff = new TargetCommand(tv, OFF);
        scenes.put(new SceneBuilder("日间").add(lightsOn).add(openCurtain).add(tvOff).build());
        scenes.put(new SceneBuilder("观影").add(lightsOff).add(closeCurtain)
                .add(new TargetCommand(tv, ON)).build());
        scenes.put(new SceneBuilder("睡眠").add(lightsOff).add(closeCurtain).add(tvOff).build());
        scenes.put(new SceneBuilder("离家").add(lightsOff).add(tvOff)
                .add(new TargetCommand(airConditioner, OFF)).add(new TargetCommand(lock, LOCK)).build());

        var cooling = new TemperatureThreshold(SENSOR, 28);
        events.subscribe(new ConsoleNotifier(cooling, "高温提醒：客厅温度超过 28℃", output));
        events.subscribe(rules);
        rules.put(new AutomationRule("cooling", cooling, new TargetCommand(airConditioner, ON)));
    }

    void configureAlarm(double threshold) {
        rules.put(new AutomationRule("high-temperature-alarm",
                new TemperatureThreshold(SENSOR, threshold), new TargetCommand(devices.find(ALARM), ON)));
    }

    private <T extends Device> T register(T device) {
        devices.register(device);
        return device;
    }
}
