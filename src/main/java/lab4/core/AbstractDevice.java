package lab4.core;

import lab4.api.Device;
import lab4.api.DeviceEvent;
import lab4.api.DeviceStatus;
import lab4.api.Operation;

import java.util.Objects;
import java.util.function.Consumer;

public abstract class AbstractDevice implements Device {
    private final String id;
    private final Consumer<DeviceEvent> publish;
    private boolean ready;

    protected AbstractDevice(String id, Consumer<DeviceEvent> publish) {
        if (Objects.requireNonNull(id, "id").isBlank()) {
            throw new IllegalArgumentException("设备 ID 不能为空");
        }
        this.id = id;
        this.publish = Objects.requireNonNull(publish, "publish");
    }

    @Override
    public final String id() {
        return id;
    }

    @Override
    public final void initialize() {
        ready = false;
        selfCheck();
        activate();
        ready = true;
    }

    @Override
    public final void restart() {
        DeviceStatus previous = status();
        initialize();
        publishStatusChange(previous);
    }

    @Override
    public final DeviceStatus status() {
        return new DeviceStatus(ready, ready ? workingState() : "未就绪");
    }

    @Override
    public final void apply(Operation operation) {
        requireReady();
        if (!supports(operation)) {
            throw new IllegalArgumentException(id + " 不支持 " + operation);
        }
        DeviceStatus previous = status();
        perform(operation);
        publishStatusChange(previous);
    }

    protected final void requireReady() {
        if (!ready) {
            throw new IllegalStateException(id + " 尚未激活");
        }
    }

    protected final void publish(DeviceEvent event) {
        publish.accept(event);
    }

    private void publishStatusChange(DeviceStatus previous) {
        DeviceStatus current = status();
        if (!current.equals(previous)) {
            publish(new DeviceEvent.StateChanged(id, previous, current));
        }
    }

    protected void selfCheck() {
        // 本地模拟设备无需检查厂商连接，适配器可覆盖此步骤。
    }

    protected abstract void activate();

    protected abstract String workingState();

    protected abstract void perform(Operation operation);
}
