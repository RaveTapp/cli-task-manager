package org.example;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class FileTaskRepository implements TaskRepository {
    @Override
    public void save(Task task) {

    }

    @Override
    public Optional<Task> findById(UUID id) {
        return Optional.empty();
    }

    @Override
    public List<Task> findAll() {
        return List.of();
    }

    @Override
    public void delete(UUID id) {

    }
}
