package lab4.api;

import java.util.Optional;

public sealed interface DeviceEvent {
    String deviceId();

    record StateChanged(String deviceId, DeviceStatus previous, DeviceStatus current)
            implements DeviceEvent {
    }

    record ReadingChanged(String deviceId, Optional<Reading> previous, Reading current)
            implements DeviceEvent {
    }

    record Reading(double temperature, double humidity) {
        public Reading {
            if (!Double.isFinite(temperature)) {
                throw new IllegalArgumentException("温度必须是有限数值");
            }
            if (!Double.isFinite(humidity) || humidity < 0 || humidity > 100) {
                throw new IllegalArgumentException("湿度必须介于 0% 和 100% 之间");
            }
        }
    }
}
