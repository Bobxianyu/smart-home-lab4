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

    /** 取消一次订阅。已开始分发的事件仍使用原快照。 */
    public boolean unsubscribe(Consumer<DeviceEvent> listener) {
        return listeners.remove(Objects.requireNonNull(listener, "listener"));
    }

    public void publish(DeviceEvent event) {
        Objects.requireNonNull(event, "event");
        for (Consumer<DeviceEvent> listener : List.copyOf(listeners)) {
            listener.accept(event);
        }
    }
}
