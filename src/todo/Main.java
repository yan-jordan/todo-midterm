package todo;

import todo.cli.Cli;
import todo.service.Todo;
import java.time.Clock;

public final class Main {
    public static void main(String[] args) {
        new Cli(new Todo(Clock.systemDefaultZone())).run();
    }
}
