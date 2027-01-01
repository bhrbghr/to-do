package todo.model;

import java.time.LocalDate;

public record User(long id, String username, String passwordHash) {}
