# CLI Task Manager
A simple command-line tool to manage tasks with due dates and status tracking.

## Requirements
- Java 25
- Gradle (or Gradle wrapper)

## Build

```bash
./gradlew shadowJar
```

## Run
```bash
java -jar app/build/libs/app.jar {command} [parameters]
```

## Examples

Add a task:
```bash
java -jar app/build/libs/app.jar add "Buy Bread" --due 2026-02-25 --desc "From the grocery store"
```

List tasks:
```bash
java -jar app/build/libs/app.jar list
```

Start a task:
```bash
java -jar app/build/libs/app.jar start 4cd6c9c2-378b-4dc6-a690-e0263e316375
```

Mark as done:
```bash
java -jar app/build/libs/app.jar done 4cd6c9c2-378b-4dc6-a690-e0263e316375
```

Delete task:
```bash
java -jar app/build/libs/app.jar delete 4cd6c9c2-378b-4dc6-a690-e0263e316375
```

## Commands

- `add "name" [--due yyyy-MM-dd] [--desc "Task description"]`
- `list`
- `start ID`
- `done ID`
- `delete ID`

## Data Storage
Tasks are stored in a local `Tasks.json`.