package todo.service;

import todo.model.*;
import todo.port.*;
import java.util.*;
import static todo.service.Rules.*;
import java.time.*;

public final class TaskService {
    private final AccountService account;
    private final BoardService boards;
    private final TaskRepository tasks;
    private final Clock clock;

    public TaskService(AccountService account, BoardService boards, TaskRepository tasks, Clock clock) {
        this.account = account;
        this.boards = boards;
        this.tasks = tasks;
        this.clock = clock;
    }

    private LocalDate deadline(String input) {
        if (input.isBlank() || input.equals("-")) return null;
        try {
            if (!input.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) throw new DateTimeException("format");
            LocalDate date = LocalDate.parse(input);
            if (date.isBefore(LocalDate.now(clock))) throw new DateTimeException("past");
            return date;
        } catch (DateTimeException e) {
            throw new IllegalArgumentException("مهلت باید تاریخ معتبر امروز یا بعد از آن باشد");
        }
    }

    public Task add(int id, String raw, String level, String date) {
        boards.board(id);
        String title = text(raw, 80);
        Priority p = Priority.parse(level);
        LocalDate due = deadline(date);
        Task t = new Task(tasks.nextId(), id, title, p, due, false);
        tasks.save(t);
        return t;
    }

    public List<Task> items(int id) {
        boards.board(id);
        return tasks.forBoard(id);
    }

    public Task task(int id) {
        account.owner();
        Task t = tasks.find(id).orElseThrow(Rules::missing);
        boards.board(t.boardId());
        return t;
    }

    public Task editable(int id) {
        Task t = task(id);
        t.requireEditable();
        return t;
    }

    public void edit(int id, String title, String level, String date) {
        Task t = editable(id);
        Task changed = t.edit(text(title, 80), Priority.parse(level), deadline(date));
        tasks.save(changed);
    }

    public void status(int id, boolean done) {
        tasks.save(task(id).status(done));
    }

    public void delete(int id, boolean confirmed) {
        task(id);
        if (confirmed) tasks.remove(id);
    }

    public List<Item> overdue() {
        LocalDate today = LocalDate.now(clock);
        return boards.mine().flatMap(b -> tasks.forBoard(b.id()).stream()
                .filter(t -> !t.done() && t.due() != null && t.due().isBefore(today))
                .map(t -> new Item(b.name(), t)))
                .sorted(Comparator.comparing((Item i) -> i.task().due())
                        .thenComparingInt(i -> i.task().id())).toList();
    }
}
