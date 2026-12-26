package lab4.automation;

import lab4.api.DeviceEvent;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

public final class RuleEngine implements Consumer<DeviceEvent> {
    private final Map<String, AutomationRule> rules = new LinkedHashMap<>();

    public void put(AutomationRule rule) {
        rules.put(rule.id(), rule);
    }

    public Optional<AutomationRule> find(String id) {
        return Optional.ofNullable(rules.get(id));
    }

    public boolean remove(String id) {
        return rules.remove(id) != null;
    }

    @Override
    public void accept(DeviceEvent event) {
        for (AutomationRule rule : List.copyOf(rules.values())) {
            rule.handle(event);
        }
    }
}
