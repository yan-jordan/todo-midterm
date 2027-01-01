package todo.service;

import todo.model.*;
import java.time.*;
import java.util.*;
import java.util.stream.Stream;

public final class Todo {
    private final Clock clock;
    private final Map<Integer, User> users = new LinkedHashMap<>();
    private final Map<Integer, Board> boards = new LinkedHashMap<>();
    private final Map<Integer, Task> tasks = new LinkedHashMap<>();
    private int userSeq, boardSeq, taskSeq;
    private User current;

    public Todo(Clock clock) {
        this.clock = clock;
    }

    private static String text(String raw, int max) {
        String s = raw.strip();
        if (s.isEmpty() || s.codePointCount(0, s.length()) > max)
            throw new IllegalArgumentException("طول متن باید بین ۱ و " + max + " باشد");
        return s;
    }

    private Optional<User> find(String name) {
        return users.values().stream().filter(u -> u.username().equals(name)).findFirst();
    }

    public void register(String username, String password) {
        String name = username.strip();
        if (name.isEmpty()) throw new IllegalArgumentException("نام کاربری الزامی است");
        if (password.isBlank() || password.codePointCount(0, password.length()) < 8)
            throw new IllegalArgumentException("رمز باید حداقل ۸ نویسه باشد");
        if (find(name).isPresent()) throw new IllegalArgumentException("نام کاربری تکراری است");
        PasswordHash hash = PasswordHash.create(password);
        users.put(++userSeq, new User(userSeq, name, hash));
    }

    public void login(String username, String password) {
        current = null;
        current = find(username.strip()).filter(u -> u.password().matches(password))
                .orElseThrow(() -> new IllegalArgumentException("نام کاربری یا رمز نادرست است"));
    }

    public void logout() { current = null; }

    public int owner() {
        if (current == null) throw new IllegalArgumentException("ابتدا وارد شوید");
        return current.id();
    }

    private Stream<Board> mine() {
        int id = owner();
        return boards.values().stream().filter(b -> b.ownerId() == id);
    }

    private static IllegalArgumentException missing() {
        return new IllegalArgumentException("مورد یافت نشد");
    }

    private Board board(int id) {
        return mine().filter(b -> b.id() == id).findFirst().orElseThrow(Todo::missing);
    }

    public Board create(String raw) {
        int ownerId = owner();
        String name = text(raw, 40);
        if (mine().anyMatch(b -> b.name().equals(name)))
            throw new IllegalArgumentException("نام فهرست تکراری است");
        Board b = new Board(++boardSeq, ownerId, name);
        boards.put(b.id(), b);
        return b;
    }

    public Map<Board, Long> lists() {
        Map<Board, Long> counts = new LinkedHashMap<>();
        mine().forEach(b -> counts.put(b, items(b.id()).stream().filter(t -> !t.done()).count()));
        return counts;
    }

    public void drop(int id) {
        if (!items(id).isEmpty()) throw new IllegalArgumentException("فهرست خالی نیست");
        boards.remove(id);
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
        board(id);
        String title = text(raw, 80);
        Priority p = Priority.parse(level);
        LocalDate due = deadline(date);
        Task t = new Task(++taskSeq, id, title, p, due, false);
        tasks.put(t.id(), t);
        return t;
    }

    public List<Task> items(int id) {
        board(id);
        return tasks.values().stream().filter(t -> t.boardId() == id).toList();
    }

    public Task task(int id) {
        owner();
        Task t = Optional.ofNullable(tasks.get(id)).orElseThrow(Todo::missing);
        board(t.boardId());
        return t;
    }

    public void edit(int id, String title, String level, String date) {
        Task t = task(id);
        Task changed = t.edit(text(title, 80), Priority.parse(level), deadline(date));
        tasks.put(id, changed);
    }

    public void status(int id, boolean done) {
        tasks.put(id, task(id).status(done));
    }

    public void delete(int id, boolean confirmed) {
        task(id);
        if (confirmed) tasks.remove(id);
    }

    public List<Item> overdue() {
        LocalDate today = LocalDate.now(clock);
        return mine().flatMap(b -> items(b.id()).stream()
                .filter(t -> !t.done() && t.due() != null && t.due().isBefore(today))
                .map(t -> new Item(b.name(), t)))
                .sorted(Comparator.comparing((Item i) -> i.task().due())
                        .thenComparingInt(i -> i.task().id())).toList();
    }
}
