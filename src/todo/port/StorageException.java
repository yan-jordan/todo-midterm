package todo.port;

/** Signals a failed storage operation, never a missing record. */
public final class StorageException extends RuntimeException {
    public StorageException(String message, Throwable cause) { super(message, cause); }
}
