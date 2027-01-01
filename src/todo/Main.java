package todo;

import todo.cli.Cli;
import todo.memory.*;
import todo.service.*;
import java.time.Clock;

public final class Main {
    public static void main(String[] args) {
        var store = new MemoryTasks();
        var account = new AccountService(new MemoryUsers());
        var boards = new BoardService(account, new MemoryBoards(), store);
        var tasks = new TaskService(account, boards, store, Clock.systemDefaultZone());
        new Cli(account, boards, tasks).run();
    }
}
