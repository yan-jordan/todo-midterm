package todo.memory;

import todo.model.Task;
import todo.port.TaskRepository;
import java.util.*;

public final class MemoryTasks implements TaskRepository {
    private final Map<Integer, Task> rows = new LinkedHashMap<>();
    private int sequence;

    @Override public int nextId() {
        return ++sequence;
    }

    @Override public Optional<Task> find(int id) {
        return Optional.ofNullable(rows.get(id));
    }

    @Override public void save(Task value) {
        rows.put(value.id(), value);
    }

    @Override public List<Task> forBoard(int id) {
        return rows.values().stream().filter(v -> v.boardId() == id).toList();
    }

    @Override public void remove(int id) {
        rows.remove(id);
    }
}
