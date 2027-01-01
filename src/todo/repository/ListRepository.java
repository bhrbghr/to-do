package todo.repository;

import todo.model.*;
import java.util.*;

public interface ListRepository {
    long nextId();
    void save(TodoList list);
    void delete(long id);
    Optional<TodoList> findById(long id);
    List<TodoList> findByOwner(long ownerId);
}
