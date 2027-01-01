package todo.service;

import todo.model.*;
import todo.repository.*;
import java.time.*;
import java.util.*;

public class TaskService {
    private final TaskRepository tasks;
    private final ListRepository lists;
    private final Session session;
    private final Clock clock;
    public TaskService(TaskRepository tasks, ListRepository lists, Session session, Clock clock) {
        this.tasks = tasks; this.lists = lists; this.session = session; this.clock = clock;
    }
    public void add(long listId, String title, Priority priority, LocalDate due) {
        ownedList(listId);
        String clean = validTitle(title);
        checkDue(due);
        tasks.save(new Task(tasks.nextId(), listId, clean, priority, due, false));
    }
    public List<Task> inList(long listId) {
        ownedList(listId);
        return tasks.findByList(listId);
    }
    public void edit(long id, String title, Priority priority, boolean changeDue, LocalDate due) {
        Task old = get(id);
        if (old.done()) throw new AppException("A completed task cannot be edited");
        String newTitle = title == null ? old.title() : validTitle(title);
        if (changeDue) checkDue(due);
        tasks.save(new Task(id, old.listId(), newTitle, priority == null ? old.priority() : priority,
            changeDue ? due : old.dueDate(), false));
    }
    public void setDone(long id, boolean done) {
        Task task = get(id);
        if (task.done() == done) throw new AppException("Task is already in this status");
        tasks.save(task.withDone(done));
    }
    public Task get(long id) {
        session.requireUser();
        Task task = tasks.findById(id).orElseThrow(AppException::notFound);
        ownedList(task.listId());
        return task;
    }
    public void delete(long id) { get(id); tasks.delete(id); }
    public List<OverdueTask> overdue() {
        LocalDate today = LocalDate.now(clock);
        return lists.findByOwner(session.requireUser()).stream()
            .flatMap(l -> tasks.findByList(l.id()).stream()
                .filter(t -> t.isOverdue(today)).map(t -> new OverdueTask(l.name(), t)))
            .sorted(Comparator.comparing((OverdueTask o) -> o.task().dueDate())
                .thenComparingLong(o -> o.task().id()))
            .toList();
    }
    private void ownedList(long id) {
        long user = session.requireUser();
        lists.findById(id).filter(l -> l.ownerId() == user).orElseThrow(AppException::notFound);
    }
    private static String validTitle(String raw) {
        String title = raw.strip();
        if (title.isEmpty() || title.length() > 80) throw new AppException("Title must be 1 to 80 characters");
        return title;
    }
    private void checkDue(LocalDate due) {
        if (due != null && due.isBefore(LocalDate.now(clock))) throw new AppException("Due date cannot be before today");
    }
}
