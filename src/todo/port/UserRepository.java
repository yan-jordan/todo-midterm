package todo.port;

import todo.model.User;
import java.util.*;

/** Single-threaded store. All operations throw StorageException on storage failure. */
public interface UserRepository {
    /** Reserve a positive ID that will not be reused. */
    int nextId();

    /** Return the matching record or Optional.empty() for no match. */
    Optional<User> findByName(String name);

    /** Insert or replace this immutable record by its reserved ID. */
    void save(User value);
}
