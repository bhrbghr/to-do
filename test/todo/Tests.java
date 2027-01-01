package todo;

import todo.model.*;
import todo.repository.*;
import todo.service.*;
import java.time.*;

public class Tests {
    static class TestClock extends Clock {
        Instant now = Instant.parse("2027-01-10T12:00:00Z");
        public ZoneId getZone() { return ZoneOffset.UTC; }
        public Clock withZone(ZoneId z) { return this; }
        public Instant instant() { return now; }
    }
    static int failed;
    static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS " : "FAIL ") + name);
        if (!ok) failed++;
    }
    static boolean rejected(Runnable r) {
        try { r.run(); return false; } catch (AppException e) { return true; }
    }
    public static void main(String[] args) {
        var users = new InMemoryUserRepository();
        var lr = new InMemoryListRepository();
        var tr = new InMemoryTaskRepository();
        var s = new Session();
        var clock = new TestClock();
        var auth = new AuthService(users, new Pbkdf2Hasher(), s);
        var lists = new ListService(lr, tr, s);
        var tasks = new TaskService(tr, lr, s, clock);
        LocalDate today = LocalDate.of(2027, 1, 10);

        check("short password", rejected(() -> auth.register("ali", "1234567")));
        auth.register(" ali ", "password1");
        check("password hashed", !users.findByUsername("ali").orElseThrow().passwordHash().contains("password1"));
        check("duplicate username", rejected(() -> auth.register("ali", "password2")));
        check("wrong password", rejected(() -> auth.login("ali", "wrongpass")) && !s.isLoggedIn());
        auth.login("ali", "password1");
        lists.create("uni");
        check("duplicate list", rejected(() -> lists.create(" uni ")));
        check("past due", rejected(() -> tasks.add(1, "x", Priority.LOW, today.minusDays(1))));
        tasks.add(1, "a", Priority.LOW, today.plusDays(1));
        tasks.add(1, "b", Priority.HIGH, today);
        Task before = tasks.get(1);
        check("atomic edit", rejected(() -> tasks.edit(1, "new", Priority.HIGH, true, today.minusDays(1)))
            && tasks.get(1).equals(before));
        check("non-empty list kept", rejected(() -> lists.delete(1)));
        clock.now = clock.now.plus(Duration.ofDays(5));
        check("overdue order", tasks.overdue().stream().map(o -> o.task().id()).toList().equals(java.util.List.of(2L, 1L)));
        tasks.setDone(1, true);
        check("same status", rejected(() -> tasks.setDone(1, true)));
        check("done not editable", rejected(() -> tasks.edit(1, "z", null, false, null)));
        check("remaining count", lists.summaries().get(0).remaining() == 1);
        s.end();
        check("logout blocks", rejected(lists::summaries));
        auth.register("sara", "password3");
        auth.login("sara", "password3");
        check("foreign list", rejected(() -> tasks.inList(1)) && rejected(() -> lists.delete(1)));
        check("foreign task", rejected(() -> tasks.delete(1)) && tr.findById(1).isPresent());
        System.out.println("failed=" + failed);
        System.exit(failed == 0 ? 0 : 1);
    }
}
