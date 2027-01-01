package todo.repository;

import todo.model.*;
import java.util.*;

public class InMemoryListRepository implements ListRepository {
    private final Map<Long, TodoList> lists = new TreeMap<>();
    private long last;
    public long nextId() { return ++last; }
    public void save(TodoList l) { lists.put(l.id(), l); }
    public void delete(long id) { lists.remove(id); }
    public Optional<TodoList> findById(long id) { return Optional.ofNullable(lists.get(id)); }
    public List<TodoList> findByOwner(long owner) {
        return lists.values().stream().filter(l -> l.ownerId() == owner).toList();
    }
}
