package org.example.cli;

import org.example.Task;
import org.example.TaskRepository;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.time.LocalDate;
import java.time.ZoneId;

@Command(name = "add", description = "Add a new task")
public class TaskAddCommand implements Runnable {

    @Parameters(paramLabel = "TITLE", description = "Task title")
    private String title;

    @Option(names = {"-d", "--due"}, description = "Due date (yyyy-MM-dd)")
    private LocalDate dueDate;

    @Option(names = {"--desc"}, description = "Task description")
    private String description;

    @Option(names = {"-s", "--status"}, description = "Task status")
    private String status;

    private final TaskRepository taskRepository;

    public TaskAddCommand(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    public void run() {
        Task.Builder builder = new Task.Builder().title(title);

        if (dueDate != null) {
            builder = builder.dueDate(dueDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        }
        if (description != null) {
            builder = builder.description(description);
        }

        Task task = builder.build();
        System.out.println("Adding task: " + task);
        taskRepository.save(task);
    }
}