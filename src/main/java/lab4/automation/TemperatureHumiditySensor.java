package lab4.automation;

import lab4.api.DeviceEvent;
import lab4.api.DeviceEvent.Reading;
import lab4.api.Operation;
import lab4.core.AbstractDevice;

import java.util.Locale;
import java.util.Optional;
import java.util.function.Consumer;

public final class TemperatureHumiditySensor extends AbstractDevice {
    private Reading lastReading;

    public TemperatureHumiditySensor(String id, Consumer<DeviceEvent> publish) {
        super(id, publish);
    }

    public void report(double temperature, double humidity) {
        requireReady();
        Reading current = new Reading(temperature, humidity);
        if (current.equals(lastReading)) {
            return;
        }
        Reading previous = lastReading;
        lastReading = current;
        publish(new DeviceEvent.ReadingChanged(id(), Optional.ofNullable(previous), current));
    }

    @Override
    public boolean supports(Operation operation) {
        return false;
    }

    @Override
    protected void activate() {
        lastReading = null;
    }

    @Override
    protected String workingState() {
        if (lastReading == null) {
            return "等待读数";
        }
        return String.format(Locale.ROOT, "%.1f℃ / %.1f%%",
                lastReading.temperature(), lastReading.humidity());
    }

    @Override
    protected void perform(Operation operation) {
        throw new UnsupportedOperationException("传感器只上报读数");
    }
}
