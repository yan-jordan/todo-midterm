package todo.model;

import java.time.LocalDate;

public record Task(int id, int boardId, String title, Priority priority, LocalDate due, boolean done) {
    public void requireEditable() {
        if (done) throw new IllegalArgumentException("کار انجام‌شده قابل ویرایش نیست");
    }

    public Task edit(String title, Priority priority, LocalDate due) {
        requireEditable();
        return new Task(id, boardId, title, priority, due, false);
    }

    public Task status(boolean value) {
        if (done == value) throw new IllegalArgumentException("وضعیت تکراری است");
        return new Task(id, boardId, title, priority, due, value);
    }
}
