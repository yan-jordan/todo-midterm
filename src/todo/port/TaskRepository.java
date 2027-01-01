package todo.port;

import todo.model.Task;
import java.util.*;

/** Single-threaded store. All operations throw StorageException on storage failure. */
public interface TaskRepository {
    /** Reserve a positive ID that will not be reused. */
    int nextId();

    /** Return the matching record or Optional.empty() for no match. */
    Optional<Task> find(int id);

    /** Insert or replace this immutable record by its reserved ID. */
    void save(Task value);

    /** Return a read-only snapshot in insertion order, empty if none match. */
    List<Task> forBoard(int id);

    /** Remove this ID if present. Missing IDs have no effect. */
    void remove(int id);
}
