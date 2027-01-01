package todo.repository;

import todo.model.*;
import java.util.*;

public interface TaskRepository {
    long nextId();
    void save(Task task);
    void delete(long id);
    Optional<Task> findById(long id);
    List<Task> findByList(long listId);
}
