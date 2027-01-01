package todo;

import java.io.*;
import java.nio.charset.StandardCharsets;

public class CliTests {
    static int failed;
    static String run(String... lines) {
        var oldIn = System.in;
        var oldOut = System.out;
        var buffer = new ByteArrayOutputStream();
        try {
            System.setIn(new ByteArrayInputStream((String.join("\n", lines) + "\n").getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
            Main.main(new String[0]);
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }
    static void check(String name, String output, String... expected) {
        int from = 0;
        for (String text : expected) {
            from = output.indexOf(text, from);
            if (from < 0) {
                System.out.println("FAIL " + name + ": " + text);
                failed++;
                return;
            }
            from += text.length();
        }
        System.out.println("PASS " + name);
    }
    public static void main(String[] args) {
        String[] login = {"1", "bahar", "password1", "2", "bahar", "password1"};
        check("register, login, logout", run("1", "bahar", "password1", "2", "bahar", "wrong", "2", "bahar", "password1", "3", "5", "0"),
            "Account created", "Wrong username or password", "3)Logout", "Please log in first");
        check("lists and tasks", run(join(login, "5", "4", "uni", "8", "1", "7", "1", "exam", "3", "", "8", "1", "6", "1", "0")),
            "You have no lists", "This list is empty", "1 | exam | High | No due date | Not done", "List is not empty");
        check("edit, status, delete", run(join(login, "4", "uni", "7", "1", "exam", "1", "2099-01-01",
            "9", "1", "final", "", "-", "10", "1", "y", "9", "1", "", "", "", "11", "1", "n", "8", "1", "11", "1", "y", "8", "1", "0")),
            "A completed task cannot be edited", "1 | final | Low | No due date | Done", "This list is empty");
        check("invalid input", run(join(login, "4", "uni", "7", "1", "x", "1", "2027-02-30", "11", "abc", "12", "0")),
            "Invalid date", "Item not found", "No overdue tasks");
        System.out.println("failed=" + failed);
        System.exit(failed == 0 ? 0 : 1);
    }
    static String[] join(String[] a, String... b) {
        var all = new java.util.ArrayList<>(java.util.List.of(a));
        all.addAll(java.util.List.of(b));
        return all.toArray(String[]::new);
    }
}
