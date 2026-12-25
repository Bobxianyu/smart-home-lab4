package lab4.scene;

import lab4.api.Command;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class SceneBuilder {
    private final String name;
    private final List<Command> commands = new ArrayList<>();

    public SceneBuilder(String name) {
        if (Objects.requireNonNull(name, "name").isBlank()) {
            throw new IllegalArgumentException("场景名不能为空");
        }
        this.name = name.strip();
    }

    public SceneBuilder add(Command command) {
        commands.add(Objects.requireNonNull(command, "command"));
        return this;
    }

    public Scene build() {
        if (commands.isEmpty()) {
            throw new IllegalStateException("场景至少需要一条控制命令");
        }
        return new Scene(name, commands);
    }
}
