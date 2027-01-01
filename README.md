# ToDo CLI — Java Task Management System

## Project Overview

ToDo CLI is a command-line task management application developed in Java 17+. It allows users to register and log in, organize tasks into separate lists, and manage their tasks.

The project was initially implemented in a simpler structure and then refactored into a layered architecture to improve separation of concerns, maintainability, and testability.

## Features

- User registration and login
- Password hashing
- Creating and deleting task lists
- Adding, editing, and deleting tasks
- Setting task priorities and due dates
- Marking tasks as completed or incomplete
- Viewing tasks and identifying overdue tasks
- User session management

## Requirements

- Java Development Kit (JDK) 17 or later
- A terminal or command-line environment

No external libraries or build tools are required.

## Project Structure

```text
.
├── src/
│   └── todo/
│       ├── Main.java
│       ├── cli/             # Command-line input and output
│       ├── model/           # User, TodoList, Task, and Priority
│       ├── repository/      # Repository interfaces and in-memory implementations
│       └── service/         # Application logic and business rules
├── initial/                 # Original implementation before refactoring
├── test/
│   └── todo/
│       ├── Tests.java       # Service-level tests
│       └── CliTests.java    # Command-line tests
├── docs/
│   ├── behavior/            # Scenario and outputs for behavioral comparison
│   ├── diagrams/            # Diagram source files and rendered diagrams
│   └── report.pdf           # Final project report
├── .gitignore
└── README.md
```

## Architecture

The refactored implementation follows a layered architecture:

- **CLI Layer:** Handles user input and displays application output.
- **Service Layer:** Implements application logic, validates operations, and enforces business rules.
- **Repository Layer:** Defines data access interfaces and provides in-memory implementations.
- **Model Layer:** Contains the main domain objects, including `User`, `TodoList`, `Task`, and `Priority`.

The `Main` class initializes the repositories and services and injects their dependencies into the CLI.

## Build and Run

From the project root, compile the source files:

```bash
rm -rf out
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name '*.java')
```

Run the application:

```bash
java -cp out todo.Main
```

## Create and Run an Executable JAR

After compiling the project, create an executable JAR:

```bash
jar --create --file todo.jar --main-class todo.Main -C out .
```

Run it with:

```bash
java -jar todo.jar
```

Make sure that the `out` directory contains only the compiled classes from the final implementation in `src`.

## Design Principles

The refactored implementation applies the following SOLID principles:

- **Single Responsibility Principle (SRP):** Input/output handling, business logic, and data access are separated into different layers.
- **Open/Closed Principle (OCP):** Repository and password-hashing implementations can be replaced without changing the services that depend on their interfaces.
- **Liskov Substitution Principle (LSP):** Repository implementations are expected to follow the contracts defined by their interfaces.
- **Interface Segregation Principle (ISP):** Separate, focused interfaces are used for users, lists, and tasks.
- **Dependency Inversion Principle (DIP):** Services depend on abstractions and receive their dependencies through constructors.

Password hashing is separated behind the `PasswordHasher` interface, with `Pbkdf2Hasher` providing the implementation.

## Repository Contracts

The repository interfaces define the following behavior:

- `findById` and `findByUsername` return an empty `Optional` when the requested item does not exist.
- `findByOwner` returns an empty list when the user has no lists.
- `findByList` returns an empty list when the list has no tasks.
- `save` inserts a new item or replaces an existing item with the same identifier.
- The in-memory list and task repositories return matching items in ID order.

`DataAccessException` is used to represent data-access errors handled by the CLI.

## Testing

The project includes service-level and command-line tests.

Compile the source and test files:

```bash
rm -rf out
mkdir -p out
javac -encoding UTF-8 -d out $(find src test -name '*.java')
```

Run the service tests:

```bash
java -cp out todo.Tests
```

Run the CLI tests:

```bash
java -cp out todo.CliTests
```

The tests cover authentication, password hashing, list and task operations, validation, session handling, and command-line behavior.

## Initial Version and Refactoring

The `initial/` directory contains the original implementation, while `src/` contains the refactored version.

The refactoring reorganizes the application into separate layers and introduces repository interfaces and dependency injection to improve modularity and testability.

## Behavioral Comparison

The `docs/behavior/` directory contains:

- `scenario.txt`: The input scenario used to test both implementations.
- `initial-output.txt`: The recorded output of the original implementation.
- `final-output.txt`: The recorded output of the refactored implementation.

To reproduce the comparison, compile and run each implementation separately using the same scenario.

Original implementation:

```bash
rm -rf out-initial
mkdir -p out-initial
javac -encoding UTF-8 -d out-initial \
  $(find initial -name '*.java')
java -cp out-initial todo.Main \
  < docs/behavior/scenario.txt
```

Refactored implementation:

```bash
rm -rf out
mkdir -p out
javac -encoding UTF-8 -d out \
  $(find src -name '*.java')
java -cp out todo.Main \
  < docs/behavior/scenario.txt
```

The generated outputs can be compared with the corresponding recorded output files in `docs/behavior/`.

## Assumptions and Limitations

- Usernames and list names are case-sensitive.
- Data is stored in memory and is lost when the application terminates.
- The application does not use a persistent database.

## Git Workflow

The project uses the following branch workflow:

- `main` contains the final version.
- `develop` is used for integration.
- Separate branches are created for individual development stages.
- Changes are merged into `develop` through Pull Requests.
- The completed version is merged into `main` through a Pull Request.

Commit messages follow the required format:

```text
<type>: <short summary>
```

The summary is written in English using the imperative form. Supported types include `init`, `feat`, `fix`, `style`, `refactor`, `docs`, `test`, and `chore`.

## Documentation

The following documentation is included in the `docs/` directory:

- `report.pdf`: Final project report.
- `diagrams/`: Diagram source files and their rendered images.
- `behavior/`: Behavioral comparison scenario and output files.
