package todo.service;

import todo.model.*;
import todo.port.*;
import java.util.*;
import static todo.service.Rules.*;
import java.util.stream.Stream;

public final class BoardService {
    private final AccountService account;
    private final BoardRepository boards;
    private final TaskRepository tasks;

    public BoardService(AccountService account, BoardRepository boards, TaskRepository tasks) {
        this.account = account;
        this.boards = boards;
        this.tasks = tasks;
    }

    Stream<Board> mine() {
        int id = account.owner();
        return boards.forOwner(id).stream();
    }

    public Board board(int id) {
        int ownerId = account.owner();
        return boards.find(id).filter(b -> b.ownerId() == ownerId).orElseThrow(Rules::missing);
    }

    public Board create(String raw) {
        int ownerId = account.owner();
        String name = text(raw, 40);
        if (mine().anyMatch(b -> b.name().equals(name)))
            throw new IllegalArgumentException("نام فهرست تکراری است");
        Board b = new Board(boards.nextId(), ownerId, name);
        boards.save(b);
        return b;
    }

    public Map<Board, Long> lists() {
        Map<Board, Long> counts = new LinkedHashMap<>();
        mine().forEach(b -> counts.put(b, tasks.forBoard(b.id()).stream().filter(t -> !t.done()).count()));
        return counts;
    }

    public void drop(int id) {
        board(id);
        if (!tasks.forBoard(id).isEmpty()) throw new IllegalArgumentException("فهرست خالی نیست");
        boards.remove(id);
    }
}
