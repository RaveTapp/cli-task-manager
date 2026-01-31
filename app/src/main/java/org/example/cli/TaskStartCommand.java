package org.example.cli;

import org.example.Task;
import org.example.TaskRepository;
import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;

import java.util.Optional;
import java.util.UUID;

@Command(name = "start", description = "Start a task")
public class TaskStartCommand implements Runnable {

    @Parameters(paramLabel = "ID", description = "Task ID")
    private UUID id;

    private final TaskRepository taskRepository;

    public TaskStartCommand(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    public void run() {
        Optional<Task> task = taskRepository.findById(id);
        if (task.isPresent()) {
            Task validTask = task.get();
            System.out.println("Starting task " + validTask.getTitle() + " (" + id + ")");
            validTask.start();
            taskRepository.save(validTask);
        } else {
            System.out.println("Task not found (" + id + ")");
        }
    }
}
