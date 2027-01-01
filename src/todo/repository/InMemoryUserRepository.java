package todo.repository;

import todo.model.*;
import java.util.*;

public class InMemoryUserRepository implements UserRepository {
    private final Map<String, User> users = new HashMap<>();
    private long last;
    public long nextId() { return ++last; }
    public void save(User u) { users.put(u.username(), u); }
    public Optional<User> findByUsername(String name) { return Optional.ofNullable(users.get(name)); }
}
