package lab4.automation;

import lab4.api.Command;
import lab4.api.DeviceEvent;

import java.util.Objects;
import java.util.function.Predicate;

public record AutomationRule(String id, Predicate<DeviceEvent> condition, Command action) {
    public AutomationRule {
        if (Objects.requireNonNull(id, "id").isBlank()) {
            throw new IllegalArgumentException("规则 ID 不能为空");
        }
        Objects.requireNonNull(condition, "condition");
        Objects.requireNonNull(action, "action");
    }

    void handle(DeviceEvent event) {
        if (condition.test(event)) {
            action.execute();
        }
    }
}
