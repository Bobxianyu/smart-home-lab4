package lab4.space;

import lab4.api.ControlTarget;
import lab4.api.Operation;

import java.util.List;
import java.util.Objects;

public final class DeviceGroup implements ControlTarget {
    private final String id;
    private final List<ControlTarget> members;

    public DeviceGroup(String id, List<ControlTarget> members) {
        this.id = Objects.requireNonNull(id, "id");
        this.members = List.copyOf(members);
    }

    @Override
    public String id() {
        return id;
    }

    @Override
    public boolean supports(Operation operation) {
        return members.stream().anyMatch(member -> member.supports(operation));
    }

    @Override
    public void apply(Operation operation) {
        boolean applied = false;
        for (ControlTarget member : members) {
            if (member.supports(operation)) {
                member.apply(operation);
                applied = true;
            }
        }
        if (!applied) {
            throw new IllegalArgumentException(id + " 中没有设备支持 " + operation);
        }
    }
}
