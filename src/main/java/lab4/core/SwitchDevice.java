package lab4.core;

import lab4.api.DeviceEvent;
import lab4.api.Operation;

import java.util.function.Consumer;

public class SwitchDevice extends AbstractDevice {
    private boolean on;

    public SwitchDevice(String id, Consumer<DeviceEvent> publish) {
        super(id, publish);
    }

    @Override
    public final boolean supports(Operation operation) {
        return operation == Operation.ON || operation == Operation.OFF;
    }

    public final boolean isOn() {
        return on;
    }

    @Override
    protected final void activate() {
        on = false;
    }

    @Override
    protected String workingState() {
        return on ? "开启" : "关闭";
    }

    @Override
    protected final void perform(Operation operation) {
        on = operation == Operation.ON;
    }
}
