package lab4.automation;

import lab4.api.DeviceEvent;
import lab4.core.SwitchDevice;

import java.util.function.Consumer;

public final class Alarm extends SwitchDevice {
    public Alarm(String id, Consumer<DeviceEvent> publish) {
        super(id, publish);
    }

    @Override
    protected String workingState() {
        return isOn() ? "报警" : "静音";
    }
}
