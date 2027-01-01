package todo.cli;

import todo.model.*;
import todo.service.*;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;

public class Cli {
    private final Scanner in = new Scanner(System.in);
    private final TodoService app;
    public Cli(TodoService app) { this.app = app; }
    public void run() {
        while (true) {
            System.out.println(app.isLoggedIn()
                ? "\n3)Logout 4)New list 5)Lists 6)Delete list 7)Add task 8)Tasks 9)Edit task 10)Status 11)Delete task 12)Overdue 0)Exit"
                : "\n1)Register 2)Login 0)Exit");
            try {
                String choice = ask("Choice");
                if (choice.equals("0")) return;
                handle(choice);
            } catch (AppException e) { System.out.println(e.getMessage()); }
            catch (DateTimeParseException e) { System.out.println("Invalid date"); }
            catch (NoSuchElementException e) { return; }
        }
    }
    private void handle(String choice) {
        switch (choice) {
            case "1" -> { app.register(ask("Username"), ask("Password")); System.out.println("Account created"); }
            case "2" -> app.login(ask("Username"), ask("Password"));
            case "3" -> app.logout();
            case "4" -> app.createList(ask("List name"));
            case "5" -> {
                var all = app.summaries();
                if (all.isEmpty()) System.out.println("You have no lists");
                all.forEach(l -> System.out.println(l.id() + " | " + l.name() + " | remaining: " + l.remaining()));
            }
            case "6" -> app.deleteList(id("List ID"));
            case "7" -> app.addTask(id("List ID"), ask("Title"),
                priority(ask("Priority 1)Low 2)Medium 3)High")), date(ask("Due date YYYY-MM-DD or empty")));
            case "8" -> {
                var all = app.inList(id("List ID"));
                if (all.isEmpty()) System.out.println("This list is empty");
                all.forEach(t -> System.out.println(show(t)));
            }
            case "9" -> {
                long id = id("Task ID");
                app.get(id);
                String title = ask("Title (empty = keep)");
                String p = ask("Priority 1/2/3 (empty = keep)");
                String d = ask("Due date (empty = keep, - = remove)");
                app.edit(id, title.isEmpty() ? null : title, p.isEmpty() ? null : priority(p),
                    !d.isEmpty(), d.equals("-") ? null : date(d));
            }
            case "10" -> app.setDone(id("Task ID"), yes("Done? y/n"));
            case "11" -> {
                long id = id("Task ID");
                app.get(id);
                if (yes("Delete? y/n")) app.deleteTask(id);
            }
            case "12" -> {
                var all = app.overdue();
                if (all.isEmpty()) System.out.println("No overdue tasks");
                all.forEach(o -> System.out.println(o.listName() + " | " + show(o.task())));
            }
            default -> System.out.println("Invalid option");
        }
    }
    private String ask(String label) {
        System.out.print(label + ": ");
        return in.nextLine();
    }
    private boolean yes(String label) {
        String a = ask(label).strip().toLowerCase();
        if (!a.equals("y") && !a.equals("n")) throw new AppException("Enter y or n only");
        return a.equals("y");
    }
    private long id(String label) {
        try { return Long.parseLong(ask(label).strip()); }
        catch (NumberFormatException e) { throw new AppException("Item not found"); }
    }
    private static Priority priority(String s) {
        return switch (s.strip()) {
            case "1" -> Priority.LOW;
            case "2" -> Priority.MEDIUM;
            case "3" -> Priority.HIGH;
            default -> throw new AppException("Invalid priority");
        };
    }
    private static LocalDate date(String s) { return s.isBlank() ? null : LocalDate.parse(s.strip()); }
    private static String show(Task t) {
        String p = switch (t.priority()) { case LOW -> "Low"; case MEDIUM -> "Medium"; case HIGH -> "High"; };
        return t.id() + " | " + t.title() + " | " + p + " | "
            + (t.dueDate() == null ? "No due date" : t.dueDate()) + " | " + (t.done() ? "Done" : "Not done");
    }
}
