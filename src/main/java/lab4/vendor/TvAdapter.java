package lab4.vendor;

import lab4.api.DeviceEvent;
import lab4.api.Operation;
import lab4.core.AbstractDevice;

import java.util.Objects;
import java.util.function.Consumer;

public final class TvAdapter extends AbstractDevice {
    private final VendorTv tv;

    public TvAdapter(String id, VendorTv tv, Consumer<DeviceEvent> publish) {
        super(id, publish);
        this.tv = Objects.requireNonNull(tv, "tv");
    }

    @Override
    public boolean supports(Operation operation) {
        return operation == Operation.ON || operation == Operation.OFF;
    }

    @Override
    protected void selfCheck() {
        if (tv.ping() != 0) {
            throw new IllegalStateException(id() + " 的厂商电视未响应");
        }
    }

    @Override
    protected void activate() {
        tv.power(false);
    }

    @Override
    protected String workingState() {
        return tv.powered() ? "开启" : "关闭";
    }

    @Override
    protected void perform(Operation operation) {
        tv.power(operation == Operation.ON);
    }
}
