package org.example;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@JsonDeserialize(builder = Task.Builder.class)
public class Task {

    private final UUID id;
    private final String title;
    private final String description;
    private Status status;
    private final Instant createdAt;
    private final Instant dueDate;

    private Task(Builder builder) {
        this.id = builder.id != null ? builder.id : UUID.randomUUID();
        this.title = Objects.requireNonNull(builder.title, "title must not be null");
        this.description = builder.description;
        this.status = builder.status != null ? builder.status : Status.TODO;
        this.createdAt = builder.createdAt != null ? builder.createdAt : Instant.now();
        this.dueDate = builder.dueDate;
    }

    @JsonPOJOBuilder(withPrefix = "")
    public static class Builder {

        private UUID id;
        private String title = "Task";
        private String description;
        private Status status;
        private Instant createdAt;
        private Instant dueDate;

        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        public Builder title(String title) {
            if(title != null && ! title.isBlank())
                this.title = Objects.requireNonNull(title, "title must not be null");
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Task task = (Task) o;
        return id.equals(task.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Task{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", status=" + status +
                ", createdAt=" + createdAt +
                ", dueDate=" + dueDate +
                '}';
    }
}
