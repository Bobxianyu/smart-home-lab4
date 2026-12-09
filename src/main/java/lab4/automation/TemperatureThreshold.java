package lab4.automation;

import lab4.api.DeviceEvent;
import lab4.api.DeviceEvent.ReadingChanged;

import java.util.Objects;
import java.util.function.Predicate;

public record TemperatureThreshold(String sensorId, double threshold)
        implements Predicate<DeviceEvent> {
    public TemperatureThreshold {
        Objects.requireNonNull(sensorId, "sensorId");
        if (!Double.isFinite(threshold)) {
            throw new IllegalArgumentException("阈值必须是有限数值");
        }
    }

    @Override
    public boolean test(DeviceEvent event) {
        if (!(event instanceof ReadingChanged reading) || !sensorId.equals(reading.deviceId())) {
            return false;
        }
        // 首次采样已超过阈值也应触发。持续高温需先回落，才会产生下一次越界。
        return reading.current().temperature() > threshold
                && reading.previous().map(value -> value.temperature() <= threshold).orElse(true);
    }
}
