package org.example;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class Task {

    private final UUID id = UUID.randomUUID();
    private final String title;
    private final String description;
    private Status status;
    private final Instant createdAt;
    private final Instant dueDate;

    private Task(Builder builder) {
        this.title = Objects.requireNonNull(builder.title, "title must not be null");
        this.description = builder.description;
        this.status = builder.status != null ? builder.status : Status.TODO;
        this.createdAt = builder.createdAt != null ? builder.createdAt : Instant.now();
        this.dueDate = builder.dueDate;
    }

    public static class Builder {

        private String title = "Task";
        private String description;
        private Status status;
        private Instant createdAt;
        private Instant dueDate;

        public Builder title(String title) {
            this.title = title;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder status(Status status) {
            this.status = status;
            return this;
        }

        public Builder createdAt(Instant createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public Builder dueDate(Instant dueDate) {
            this.dueDate = dueDate;
            return this;
        }

        public Task build() {
            return new Task(this);
        }
    }

    public Builder toBuilder() {
        return new Builder().title(this.title).description(this.description).status(this.status).createdAt(this.createdAt).dueDate(this.dueDate);
    }

    public UUID getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public Status getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Optional<Instant> getDueDate() {
        return Optional.ofNullable(dueDate);
    }

    public void start() {
        this.status = Status.IN_PROGRESS;
    }

    public void markDone() {
        this.status = Status.DONE;
    }

}
