package todo.memory;

import todo.model.User;
import todo.port.UserRepository;
import java.util.*;

public final class MemoryUsers implements UserRepository {
    private final Map<Integer, User> rows = new LinkedHashMap<>();
    private int sequence;

    @Override public int nextId() {
        return ++sequence;
    }

    @Override public Optional<User> findByName(String name) {
        return rows.values().stream().filter(u -> u.username().equals(name)).findFirst();
    }

    @Override public void save(User value) {
        rows.put(value.id(), value);
    }
}
