package lab4.scene;

import lab4.api.Command;

import java.util.List;

public final class Scene {
    private final String name;
    private final List<Command> commands;

    Scene(String name, List<Command> commands) {
        this.name = name;
        this.commands = List.copyOf(commands);
    }

    public String name() {
        return name;
    }

    void activate() {
        commands.forEach(Command::execute);
    }
}
