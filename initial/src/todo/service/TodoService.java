package todo.service;

import todo.model.*;
import java.time.*;
import java.util.*;

public class TodoService {
    private final Map<String, User> users = new HashMap<>();
    private final Map<Long, TodoList> lists = new TreeMap<>();
    private final Map<Long, Task> tasks = new TreeMap<>();
    private final Pbkdf2Hasher hasher = new Pbkdf2Hasher();
    private long lastUser, lastList, lastTask;
    private Long current;

    public boolean isLoggedIn() { return current != null; }
    public void logout() { current = null; }

    public void register(String username, String password) {
        String name = username.strip();
        if (name.isEmpty() || password.isEmpty()) throw new AppException("Username and password are required");
        if (password.length() < 8) throw new AppException("Password must be at least 8 characters");
        if (users.containsKey(name)) throw new AppException("Username already exists");
        users.put(name, new User(++lastUser, name, hasher.hash(password)));
    }
    public void login(String username, String password) {
        User u = users.get(username.strip());
        if (u == null || !hasher.matches(password, u.passwordHash()))
            throw new AppException("Wrong username or password");
        current = u.id();
    }
    public void createList(String raw) {
        long user = user();
        String name = raw.strip();
        if (name.isEmpty() || name.length() > 40) throw new AppException("List name must be 1 to 40 characters");
        if (myLists().stream().anyMatch(l -> l.name().equals(name)))
            throw new AppException("You already have a list with this name");
        lists.put(++lastList, new TodoList(lastList, user, name));
    }
    public List<ListSummary> summaries() {
        return myLists().stream().map(l -> new ListSummary(l.id(), l.name(),
            tasksOf(l.id()).stream().filter(t -> !t.done()).count())).toList();
    }
    public void deleteList(long id) {
        ownedList(id);
        if (!tasksOf(id).isEmpty()) throw new AppException("List is not empty and cannot be deleted");
        lists.remove(id);
    }
    public void addTask(long listId, String title, Priority priority, LocalDate due) {
        ownedList(listId);
        String clean = validTitle(title);
        checkDue(due);
        tasks.put(++lastTask, new Task(lastTask, listId, clean, priority, due, false));
    }
    public List<Task> inList(long listId) {
        ownedList(listId);
        return tasksOf(listId);
    }
    public Task get(long id) {
        user();
        Task task = tasks.get(id);
        if (task == null) throw new AppException("Item not found");
        ownedList(task.listId());
        return task;
    }
    public void edit(long id, String title, Priority priority, boolean changeDue, LocalDate due) {
        Task old = get(id);
        if (old.done()) throw new AppException("A completed task cannot be edited");
        String newTitle = title == null ? old.title() : validTitle(title);
        if (changeDue) checkDue(due);
        tasks.put(id, new Task(id, old.listId(), newTitle, priority == null ? old.priority() : priority,
            changeDue ? due : old.dueDate(), false));
    }
    public void setDone(long id, boolean done) {
        Task task = get(id);
        if (task.done() == done) throw new AppException("Task is already in this status");
        tasks.put(id, task.withDone(done));
    }
    public void deleteTask(long id) { get(id); tasks.remove(id); }
    public List<OverdueTask> overdue() {
        return myLists().stream()
            .flatMap(l -> tasksOf(l.id()).stream().filter(t -> t.isOverdue(LocalDate.now()))
                .map(t -> new OverdueTask(l.name(), t)))
            .sorted(Comparator.comparing((OverdueTask o) -> o.task().dueDate())
                .thenComparingLong(o -> o.task().id()))
            .toList();
    }
    private long user() {
        if (current == null) throw new AppException("Please log in first");
        return current;
    }
    private List<TodoList> myLists() {
        long user = user();
        return lists.values().stream().filter(l -> l.ownerId() == user).toList();
    }
    private List<Task> tasksOf(long listId) {
        return tasks.values().stream().filter(t -> t.listId() == listId).toList();
    }
    private void ownedList(long id) {
        long user = user();
        TodoList list = lists.get(id);
        if (list == null || list.ownerId() != user) throw new AppException("Item not found");
    }
    private static String validTitle(String raw) {
        String title = raw.strip();
        if (title.isEmpty() || title.length() > 80) throw new AppException("Title must be 1 to 80 characters");
        return title;
    }
    private void checkDue(LocalDate due) {
        if (due != null && due.isBefore(LocalDate.now())) throw new AppException("Due date cannot be before today");
    }
}
