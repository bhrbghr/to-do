package todo.service;

import todo.model.*;
import todo.repository.*;
import java.time.*;
import java.util.*;

public class ListService {
    private final ListRepository lists;
    private final TaskRepository tasks;
    private final Session session;
    public ListService(ListRepository lists, TaskRepository tasks, Session session) {
        this.lists = lists; this.tasks = tasks; this.session = session;
    }
    public void create(String rawName) {
        long user = session.requireUser();
        String name = rawName.strip();
        if (name.isEmpty() || name.length() > 40) throw new AppException("List name must be 1 to 40 characters");
        if (lists.findByOwner(user).stream().anyMatch(l -> l.name().equals(name)))
            throw new AppException("You already have a list with this name");
        lists.save(new TodoList(lists.nextId(), user, name));
    }
    public List<ListSummary> summaries() {
        return lists.findByOwner(session.requireUser()).stream()
            .map(l -> new ListSummary(l.id(), l.name(),
                tasks.findByList(l.id()).stream().filter(t -> !t.done()).count()))
            .toList();
    }
    public void delete(long id) {
        owned(id);
        if (!tasks.findByList(id).isEmpty()) throw new AppException("List is not empty and cannot be deleted");
        lists.delete(id);
    }
    TodoList owned(long id) {
        long user = session.requireUser();
        return lists.findById(id).filter(l -> l.ownerId() == user).orElseThrow(AppException::notFound);
    }
}
