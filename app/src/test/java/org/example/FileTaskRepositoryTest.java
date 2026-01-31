package org.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class FileTaskRepositoryTest {

    Path filePath;
    private TaskRepository taskRepository;
    private Task.Builder taskBuilder;

    @TempDir
    Path tempDir;


    @BeforeEach
    void setUp() {
        filePath = tempDir.resolve("testTasks.json");
        taskRepository = new FileTaskRepository(filePath);
        taskBuilder = new Task.Builder();
    }

    @Test
    void save_shouldWriteTaskToFile() {
        Task task = taskBuilder
                .title("Wash clothes")
                .description("Use warm water")
                .build();

        taskRepository.save(task);

        List<Task> allTasks = taskRepository.findAll();
        assertEquals(1, allTasks.size());
        assertEquals(task.getTitle(), allTasks.getFirst().getTitle());
        assertEquals(task.getDescription(), allTasks.getFirst().getDescription());
    }

    @Test
    void save_shouldUpdateExistingTask() {
        Task originalTask = taskBuilder
                .title("Original title")
                .description("Original description")
                .build();
        taskRepository.save(originalTask);

        Task taskWithSameId = new Task.Builder()
                .title("Updated title")
                .description("Updated description")
                .id(originalTask.getId())
                .build();

        taskRepository.save(taskWithSameId);

        List<Task> updatedTasks = taskRepository.findAll();
        assertEquals(1, updatedTasks.size());
        assertEquals("Updated title", updatedTasks.getFirst().getTitle());
    }

    @Test
    void findById_shouldReturnTaskWhenExists() {
        Task task = taskBuilder
                .title("Find me")
                .description("I should be found")
                .build();
        taskRepository.save(task);

        Optional<Task> foundTask = taskRepository.findById(task.getId());

        assertTrue(foundTask.isPresent());
        assertEquals(task, foundTask.get());
    }

    @Test
    void findById_shouldReturnEmptyWhenNotExists() {
        UUID nonExistingId = UUID.randomUUID();

        Optional<Task> foundTask = taskRepository.findById(nonExistingId);

        assertFalse(foundTask.isPresent());
    }

    @Test
    void findAll_shouldReturnEmptyListWhenFileDoesNotExist() {
        List<Task> tasks = taskRepository.findAll();

        assertTrue(tasks.isEmpty());
    }

    @Test
    void findAll_shouldReturnAllTasks() {
        Task task1 = taskBuilder.title("Task 1").build();
        Task task2 = taskBuilder.title("Task 2").build();
        Task task3 = taskBuilder.title("Task 3").build();

        taskRepository.save(task1);
        taskRepository.save(task2);
        taskRepository.save(task3);

        List<Task> tasks = taskRepository.findAll();

        assertEquals(3, tasks.size());
        assertTrue(tasks.stream().anyMatch(t -> t.getTitle().equals("Task 1")));
        assertTrue(tasks.stream().anyMatch(t -> t.getTitle().equals("Task 2")));
        assertTrue(tasks.stream().anyMatch(t -> t.getTitle().equals("Task 3")));
    }

    @Test
    void delete_shouldRemoveTask() {
        Task task1 = taskBuilder.title("Task to keep").build();
        Task task2 = taskBuilder.title("Task to delete").build();

        taskRepository.save(task1);
        taskRepository.save(task2);

        assertEquals(2, taskRepository.findAll().size());

        taskRepository.delete(task2.getId());

        List<Task> remainingTasks = taskRepository.findAll();
        assertEquals(1, remainingTasks.size());
        assertEquals(task1, remainingTasks.getFirst());
        assertFalse(taskRepository.findById(task2.getId()).isPresent());
    }

    @Test
    void delete_shouldDoNothingWhenTaskDoesNotExist() {
        Task task = taskBuilder.title("Existing task").build();
        taskRepository.save(task);
        UUID nonExistingId = UUID.randomUUID();

        taskRepository.delete(nonExistingId);

        List<Task> tasks = taskRepository.findAll();
        assertEquals(1, tasks.size());
        assertEquals(task, tasks.getFirst());
    }

    @Test
    void save_shouldHandleMultipleSaves() {
        Task task = taskBuilder.title("Test Task").build();

        taskRepository.save(task);
        taskRepository.save(task);
        taskRepository.save(task);

        List<Task> tasks = taskRepository.findAll();
        assertEquals(1, tasks.size());
    }

    @Test
    void testFilePersistence() {
        Task task = taskBuilder
                .title("Persistent task")
                .description("Should survive")
                .build();
        taskRepository.save(task);

        TaskRepository newRepository = new FileTaskRepository(filePath);

        List<Task> tasks = newRepository.findAll();
        assertEquals(1, tasks.size());
        assertEquals(task, tasks.getFirst());
    }
}