package todo.model;

import java.time.LocalDate;

public record Task(int id, int boardId, String title, Priority priority, LocalDate due, boolean done) {
    public Task edit(String title, Priority priority, LocalDate due) {
        if (done) throw new IllegalArgumentException("کار انجام‌شده قابل ویرایش نیست");
        return new Task(id, boardId, title, priority, due, false);
    }

    public Task status(boolean value) {
        if (done == value) throw new IllegalArgumentException("وضعیت تکراری است");
        return new Task(id, boardId, title, priority, due, value);
    }
}
