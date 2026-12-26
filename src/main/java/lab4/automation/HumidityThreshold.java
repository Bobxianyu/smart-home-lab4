package lab4.automation;

import java.util.Objects;
import java.util.function.Predicate;
import lab4.api.DeviceEvent;

/** 湿度百分比首次超限或从阈值及以下升到阈值以上时触发。 */
public record HumidityThreshold(String sensorId, double threshold) implements Predicate<DeviceEvent> {
    public HumidityThreshold {
        if (Objects.requireNonNull(sensorId).isBlank()) {
            throw new IllegalArgumentException("传感器 ID 不能为空");
        }
        if (!Double.isFinite(threshold) || threshold < 0 || threshold > 100) {
            throw new IllegalArgumentException("湿度阈值必须介于 0 和 100 之间");
        }
    }

    @Override
    public boolean test(DeviceEvent event) {
        return event instanceof DeviceEvent.ReadingChanged reading
                && sensorId.equals(reading.deviceId())
                && reading.current().humidity() > threshold
                && reading.previous().map(r -> r.humidity() <= threshold).orElse(true);
    }
}
