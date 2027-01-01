package todo.memory;

import todo.model.Board;
import todo.port.BoardRepository;
import java.util.*;

public final class MemoryBoards implements BoardRepository {
    private final Map<Integer, Board> rows = new LinkedHashMap<>();
    private int sequence;

    @Override public int nextId() {
        return ++sequence;
    }

    @Override public Optional<Board> find(int id) {
        return Optional.ofNullable(rows.get(id));
    }

    @Override public void save(Board value) {
        rows.put(value.id(), value);
    }

    @Override public List<Board> forOwner(int id) {
        return rows.values().stream().filter(v -> v.ownerId() == id).toList();
    }

    @Override public void remove(int id) {
        rows.remove(id);
    }
}
