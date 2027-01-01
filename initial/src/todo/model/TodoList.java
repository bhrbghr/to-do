package todo.model;

import java.time.LocalDate;

public record TodoList(long id, long ownerId, String name) {}
