package org.example.cli;

import org.example.TaskRepository;
import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;

import java.util.UUID;

@Command(name = "delete", description = "Delete a task")
public class TaskDeleteCommand implements Runnable {

    @Parameters(paramLabel = "ID", description = "Task ID")
    private UUID id;

    private final TaskRepository taskRepository;

    public TaskDeleteCommand(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    public void run() {
        System.out.println("Deleting task: " + id);
        taskRepository.delete(id);
    }
}
