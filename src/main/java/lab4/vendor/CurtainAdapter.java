package lab4.vendor;

import lab4.api.DeviceEvent;
import lab4.api.Operation;
import lab4.core.AbstractDevice;

import java.util.Objects;
import java.util.function.Consumer;

public final class CurtainAdapter extends AbstractDevice {
    private final VendorCurtain curtain;

    public CurtainAdapter(String id, VendorCurtain curtain, Consumer<DeviceEvent> publish) {
        super(id, publish);
        this.curtain = Objects.requireNonNull(curtain, "curtain");
    }

    @Override
    public boolean supports(Operation operation) {
        return operation == Operation.OPEN || operation == Operation.CLOSE;
    }

    @Override
    protected void selfCheck() {
        if (!curtain.connected()) {
            throw new IllegalStateException(id() + " 的厂商窗帘未连接");
        }
    }

    @Override
    protected void activate() {
        curtain.moveTo(0);
    }

    @Override
    protected String workingState() {
        return curtain.position() == 0 ? "关闭" : "打开";
    }

    @Override
    protected void perform(Operation operation) {
        curtain.moveTo(operation == Operation.OPEN ? 100 : 0);
    }
}
