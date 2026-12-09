package lab4.control;

import lab4.api.Command;
import lab4.api.ControlTarget;
import lab4.api.Operation;

import java.util.Objects;

public record TargetCommand(ControlTarget target, Operation operation) implements Command {
    public TargetCommand {
        Objects.requireNonNull(target, "target");
        Objects.requireNonNull(operation, "operation");
    }

    @Override
    public void execute() {
        target.apply(operation);
    }
}
