package todo;

import todo.cli.Cli;
import todo.repository.*;
import todo.service.*;
import java.time.Clock;

public class Main {
    public static void main(String[] args) {
        var users = new InMemoryUserRepository();
        var lists = new InMemoryListRepository();
        var tasks = new InMemoryTaskRepository();
        var session = new Session();
        new Cli(session, new AuthService(users, new Pbkdf2Hasher(), session),
            new ListService(lists, tasks, session),
            new TaskService(tasks, lists, session, Clock.systemDefaultZone())).run();
    }
}
