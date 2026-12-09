package lab4.automation;

import lab4.api.DeviceEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public final class EventBus {
    private final List<Consumer<DeviceEvent>> listeners = new ArrayList<>();

    public void subscribe(Consumer<DeviceEvent> listener) {
        listeners.add(Objects.requireNonNull(listener, "listener"));
    }

    public void publish(DeviceEvent event) {
        Objects.requireNonNull(event, "event");
        for (Consumer<DeviceEvent> listener : List.copyOf(listeners)) {
            listener.accept(event);
        }
    }
}
