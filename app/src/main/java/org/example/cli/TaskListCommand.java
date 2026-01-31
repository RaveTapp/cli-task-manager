package org.example.cli;

import org.example.Task;
import org.example.TaskRepository;
import picocli.CommandLine.Command;

@Command(name = "list", description = "List all tasks")
public class TaskListCommand implements Runnable {

    private final TaskRepository taskRepository;

    public TaskListCommand(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    public void run() {
        System.out.println("Listing tasks ...");
        for (Task task : taskRepository.findAll()) {
            System.out.println(task);
        }
    }
}
