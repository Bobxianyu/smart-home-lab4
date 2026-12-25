package lab4.scene;

import lab4.api.Command;

import java.util.List;

/** 已构建的场景也是一条宏命令，可交给自动化规则执行。 */
public final class Scene implements Command {
    private final String name;
    private final List<Command> commands;

    Scene(String name, List<Command> commands) {
        this.name = name;
        this.commands = List.copyOf(commands);
    }

    public String name() {
        return name;
    }

    @Override
    public void execute() {
        // 某一步失败时向调用者传播异常，不再下发后续命令。
        for (Command command : commands) {
            command.execute();
        }
    }
}
