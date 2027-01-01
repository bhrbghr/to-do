# ToDo CLI — Initial Implementation

## Overview

This directory contains the initial implementation of the ToDo CLI application, developed in Java 17+.

The application provides a command-line interface for managing users, task lists, and tasks. This version serves as the baseline for the refactoring process presented in the main project.

## Features

- User registration and login
- Password hashing using PBKDF2
- Creating and managing task lists
- Adding, editing, and deleting tasks
- Setting task priorities and due dates
- Marking tasks as completed or incomplete
- Viewing task lists and task information
- Identifying overdue tasks

## Requirements

- Java Development Kit (JDK) 17 or later
- A terminal or command-line environment

No external libraries or build tools are required.

## Project Structure

```text
initial/
└── src/
    └── todo/
        ├── Main.java
        ├── cli/
        │   └── Cli.java
        ├── model/
        │   ├── User.java
        │   ├── TodoList.java
        │   ├── Task.java
        │   └── Priority.java
        └── service/
            ├── TodoService.java
            ├── AppException.java
            ├── ListSummary.java
            ├── OverdueTask.java
            └── Pbkdf2Hasher.java
```

## Architecture

The initial implementation uses a relatively simple structure with three main packages:

- **CLI Layer:** The `Cli` class handles command-line interaction, receives user input, and displays results.
- **Service Layer:** `TodoService` contains the main application logic and coordinates user, list, and task operations.
- **Model Layer:** Contains the domain classes, including `User`, `TodoList`, `Task`, and `Priority`.

The `Main` class creates the service and passes it to the CLI.

## Build and Run

Run the following commands from the `initial/` directory.

Compile the source files:

```bash
rm -rf out
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name '*.java')
```

Start the application:

```bash
java -cp out todo.Main
```

## Password Hashing

The initial implementation uses `Pbkdf2Hasher` to handle password hashing with PBKDF2.

## Exceptions and Service Results

- `AppException` represents application-level errors.
- `ListSummary` represents summarized task-list information.
- `OverdueTask` represents information about overdue tasks.

## Baseline for Refactoring

This implementation is the baseline version of the project.

The refactored implementation is located in the main project’s `src/` directory. It reorganizes responsibilities into separate layers and introduces repository interfaces and dependency injection.

The behavior of both implementations can be compared using the shared scenario and recorded outputs in the main project’s `docs/behavior/` directory.
