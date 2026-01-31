package org.example.cli;

import org.example.Task;
import org.example.TaskRepository;
import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;

import java.util.Optional;
import java.util.UUID;

@Command(name = "done", description = "Complete a task")
public class TaskDoneCommand implements Runnable {

    @Parameters(paramLabel = "ID", description = "Task ID")
    private UUID id;

    private final TaskRepository taskRepository;

    public TaskDoneCommand(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    public void run() {
        Optional<Task> task = taskRepository.findById(id);
        if (task.isPresent()) {
            Task validTask = task.get();
            System.out.println("Checking task complete, " + validTask.getTitle() + " (" + id + ")");
            validTask.markDone();
            taskRepository.save(validTask);
        } else {
            System.out.println("Task not found (" + id + ")");
        }
    }
}
