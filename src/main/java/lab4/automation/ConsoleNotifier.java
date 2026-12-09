package lab4.automation;

import lab4.api.DeviceEvent;

import java.io.PrintStream;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Predicate;

public final class ConsoleNotifier implements Consumer<DeviceEvent> {
    private final Predicate<DeviceEvent> condition;
    private final String message;
    private final PrintStream output;

    public ConsoleNotifier(Predicate<DeviceEvent> condition, String message, PrintStream output) {
        this.condition = Objects.requireNonNull(condition, "condition");
        this.message = Objects.requireNonNull(message, "message");
        this.output = Objects.requireNonNull(output, "output");
    }

    @Override
    public void accept(DeviceEvent event) {
        if (condition.test(event)) {
            output.println(message);
        }
    }
}
