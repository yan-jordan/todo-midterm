package todo.port;

import todo.model.Board;
import java.util.*;

/** Single-threaded store. All operations throw StorageException on storage failure. */
public interface BoardRepository {
    /** Reserve a positive ID that will not be reused. */
    int nextId();

    /** Return the matching record or Optional.empty() for no match. */
    Optional<Board> find(int id);

    /** Insert or replace this immutable record by its reserved ID. */
    void save(Board value);

    /** Return a read-only snapshot in insertion order, empty if none match. */
    List<Board> forOwner(int id);

    /** Remove this ID if present. Missing IDs have no effect. */
    void remove(int id);
}
