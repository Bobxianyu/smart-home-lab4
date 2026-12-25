package lab4.control;

import lab4.api.DeviceEvent;
import lab4.api.Operation;
import lab4.core.AbstractDevice;

import java.util.function.Consumer;

public final class DoorLock extends AbstractDevice {
    private boolean locked;

    public DoorLock(String id, Consumer<DeviceEvent> publish) {
        super(id, publish);
    }

    @Override
    public boolean supports(Operation operation) {
        return operation == Operation.LOCK || operation == Operation.UNLOCK;
    }

    @Override
    protected void activate() {
        // 门锁初始化和重启都保留原来的锁定状态。
    }

    @Override
    protected String workingState() {
        return locked ? "已上锁" : "已解锁";
    }

    public boolean isLocked() {
        requireReady();
        return locked;
    }

    @Override
    protected void perform(Operation operation) {
        locked = operation == Operation.LOCK;
    }
}
