package org.example;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class FileTaskRepository implements TaskRepository {

    private final Path filePath;
    private final ObjectMapper objectMapper;

    public FileTaskRepository(Path filePath) {
        this.filePath = filePath;
        this.objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .registerModule(new Jdk8Module());
    }

    @Override
    public void save(Task task) {
        List<Task> tasks = findAll();

        tasks.removeIf(t -> t.getId().equals(task.getId()));
        tasks.add(task);

        writeAll(tasks);
    }

    @Override
    public Optional<Task> findById(UUID id) {
        return findAll().stream()
                .filter(task -> task.getId().equals(id))
                .findFirst();
    }

    @Override
    public List<Task> findAll() {
        if (!Files.exists(filePath)) {
            return new ArrayList<>();
        }

        try {
            return objectMapper.readValue(
                    filePath.toFile(),
                    new TypeReference<>() {
                    }
            );
        } catch (IOException e) {
            throw new RuntimeException("Failed to read tasks file", e);
        }
    }

    @Override
    public void delete(UUID id) {
        List<Task> tasks = findAll();
        tasks.removeIf(task -> task.getId().equals(id));
        writeAll(tasks);
    }

    private void writeAll(List<Task> tasks) {
        try {
            objectMapper.writerWithDefaultPrettyPrinter()
                    .writeValue(filePath.toFile(), tasks);
        } catch (IOException e) {
            throw new RuntimeException("Failed to write tasks file", e);
        }
    }
}
