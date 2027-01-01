package todo.model;

import java.time.LocalDate;

public record Task(long id, long listId, String title, Priority priority, LocalDate dueDate, boolean done) {
    public Task withDone(boolean value) { return new Task(id, listId, title, priority, dueDate, value); }
    public boolean isOverdue(LocalDate today) { return !done && dueDate != null && dueDate.isBefore(today); }
}
