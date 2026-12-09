package lab4.core;

import lab4.api.Device;
import lab4.api.DeviceStatus;
import lab4.api.Operation;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

public final class DeviceManager {
    private final Map<String, Device> devices = new LinkedHashMap<>();

    public void register(Device device) {
        String id = device.id();
        if (devices.containsKey(id)) {
            throw new IllegalArgumentException("设备 ID 已注册：" + id);
        }
        device.initialize();
        devices.put(id, device);
    }

    public Device find(String id) {
        Device device = devices.get(id);
        if (device == null) {
            throw new NoSuchElementException("设备未注册：" + id);
        }
        return device;
    }

    public List<Device> devices() {
        return List.copyOf(devices.values());
    }

    public DeviceStatus status(String id) {
        return find(id).status();
    }

    public void control(String id, Operation operation) {
        find(id).apply(operation);
    }

    public void restart(String id) {
        find(id).restart();
    }
}
