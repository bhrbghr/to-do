package todo.repository;

import todo.model.*;
import java.util.*;

public class InMemoryTaskRepository implements TaskRepository {
    private final Map<Long, Task> tasks = new TreeMap<>();
    private long last;
    public long nextId() { return ++last; }
    public void save(Task t) { tasks.put(t.id(), t); }
    public void delete(long id) { tasks.remove(id); }
    public Optional<Task> findById(long id) { return Optional.ofNullable(tasks.get(id)); }
    public List<Task> findByList(long listId) {
        return tasks.values().stream().filter(t -> t.listId() == listId).toList();
    }
}
