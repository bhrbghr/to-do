package todo;

import todo.cli.Cli;
import todo.service.TodoService;

public class Main {
    public static void main(String[] args) {
        new Cli(new TodoService()).run();
    }
}
