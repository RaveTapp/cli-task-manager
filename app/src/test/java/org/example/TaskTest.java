package org.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class TaskTest {

    private UUID testId;
    private String testTitle;
    private String testDescription;
    private Instant testCreatedAt;
    private Instant testDueDate;

    @BeforeEach
    void setUp() {
        testId = UUID.randomUUID();
        testTitle = "Test Task";
        testDescription = "Test Description";
        testCreatedAt = Instant.now().minusSeconds(3600); // 1 hour ago
        testDueDate = Instant.now().plusSeconds(3600 * 24); // 1 day from now
    }

    @Nested
    @DisplayName("Builder Tests")
    class BuilderTests {

        @Test
        @DisplayName("Should create task with all properties")
        void shouldCreateTaskWithAllProperties() {
            Task task = new Task.Builder()
                    .id(testId)
                    .title(testTitle)
                    .description(testDescription)
                    .status(Status.IN_PROGRESS)
                    .createdAt(testCreatedAt)
                    .dueDate(testDueDate)
                    .build();

            assertAll(
                    () -> assertEquals(testId, task.getId()),
                    () -> assertEquals(testTitle, task.getTitle()),
                    () -> assertEquals(testDescription, task.getDescription()),
                    () -> assertEquals(Status.IN_PROGRESS, task.getStatus()),
                    () -> assertEquals(testCreatedAt, task.getCreatedAt()),
                    () -> assertEquals(testDueDate, task.getDueDate().orElse(null))
            );
        }

        @Test
        @DisplayName("Should create task with default values when optional fields are not set")
        void shouldCreateTaskWithDefaultValues() {
            Task task = new Task.Builder()
                    .title(testTitle)
                    .build();

            assertAll(
                    () -> assertNotNull(task.getId()),
                    () -> assertEquals(testTitle, task.getTitle()),
                    () -> assertNull(task.getDescription()),
                    () -> assertEquals(Status.TODO, task.getStatus()),
                    () -> assertNotNull(task.getCreatedAt()),
                    () -> assertTrue(task.getDueDate().isEmpty())
            );
        }

        @Test
        @DisplayName("Should generate random UUID when id is not provided")
        void shouldGenerateRandomIdWhenNotProvided() {
            Task task1 = new Task.Builder().title("Task 1").build();
            Task task2 = new Task.Builder().title("Task 2").build();

            assertNotNull(task1.getId());
            assertNotNull(task2.getId());
            assertNotEquals(task1.getId(), task2.getId());
        }

        @Test
        @DisplayName("Should set default title when not provided")
        void shouldSetDefaultTitle() {
            Task task = new Task.Builder().build();
            assertEquals("Task", task.getTitle());
        }

        @Test
        @DisplayName("Should set created at to current time when not provided")
        void shouldSetCreatedAtToNow() {
            Instant before = Instant.now();
            Task task = new Task.Builder().title(testTitle).build();
            Instant after = Instant.now();

            assertTrue(
                    task.getCreatedAt().isAfter(before.minusSeconds(1)) &&
                            task.getCreatedAt().isBefore(after.plusSeconds(1)),
                    "CreatedAt should be between before and after timestamps"
            );
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"  "})
        @DisplayName("Should use default when title is null or blank")
        void shouldUseDefaultWhenTitleIsNullOrBlank(String invalidTitle) {
            Task.Builder builder = new Task.Builder().title(invalidTitle);

            assertEquals("Task", builder.build().getTitle());
        }
    }

    @Nested
    @DisplayName("Getter Tests")
    class GetterTests {

        @Test
        @DisplayName("Should return Optional.empty for null due date")
        void shouldReturnEmptyOptionalForNullDueDate() {
            Task task = new Task.Builder()
                    .title(testTitle)
                    .build();

            assertTrue(task.getDueDate().isEmpty());
        }

        @Test
        @DisplayName("Should return Optional containing due date when set")
        void shouldReturnOptionalWithDueDate() {
            Task task = new Task.Builder()
                    .title(testTitle)
                    .dueDate(testDueDate)
                    .build();

            assertTrue(task.getDueDate().isPresent());
            assertEquals(testDueDate, task.getDueDate().get());
        }
    }

    @Nested
    @DisplayName("State Change Tests")
    class StateChangeTests {

        @Test
        @DisplayName("Should change status to IN_PROGRESS when start is called")
        void shouldChangeStatusToInProgress() {
            Task task = new Task.Builder()
                    .title(testTitle)
                    .status(Status.TODO)
                    .build();

            task.start();
            assertEquals(Status.IN_PROGRESS, task.getStatus());
        }

        @Test
        @DisplayName("Should change status to DONE when markDone is called")
        void shouldChangeStatusToDone() {
            Task task = new Task.Builder()
                    .title(testTitle)
                    .status(Status.IN_PROGRESS)
                    .build();

            task.markDone();
            assertEquals(Status.DONE, task.getStatus());
        }

        @Test
        @DisplayName("Should be able to transition from TODO to DONE via start and markDone")
        void shouldTransitionFromTodoToDone() {
            Task task = new Task.Builder()
                    .title(testTitle)
                    .status(Status.TODO)
                    .build();

            assertEquals(Status.TODO, task.getStatus());

            task.start();
            assertEquals(Status.IN_PROGRESS, task.getStatus());

            task.markDone();
            assertEquals(Status.DONE, task.getStatus());
        }
    }

    @Nested
    @DisplayName("toBuilder Tests")
    class ToBuilderTests {

        @Test
        @DisplayName("Should create builder with same properties except id")
        void shouldCreateBuilderWithSameProperties() {
            Task original = new Task.Builder()
                    .id(testId)
                    .title(testTitle)
                    .description(testDescription)
                    .status(Status.IN_PROGRESS)
                    .createdAt(testCreatedAt)
                    .dueDate(testDueDate)
                    .build();

            Task.Builder builder = original.toBuilder();
            Task copy = builder.build();

            assertAll(
                    () -> assertNotEquals(original.getId(), copy.getId(), "IDs should be different"),
                    () -> assertEquals(original.getTitle(), copy.getTitle()),
                    () -> assertEquals(original.getDescription(), copy.getDescription()),
                    () -> assertEquals(original.getStatus(), copy.getStatus()),
                    () -> assertEquals(original.getCreatedAt(), copy.getCreatedAt()),
                    () -> assertEquals(original.getDueDate(), copy.getDueDate())
            );
        }

        @Test
        @DisplayName("Should allow modification through toBuilder")
        void shouldAllowModificationThroughToBuilder() {
            Task original = new Task.Builder()
                    .title("Original Title")
                    .description("Original Description")
                    .build();

            Task modified = original.toBuilder()
                    .title("Modified Title")
                    .description("Modified Description")
                    .status(Status.DONE)
                    .build();

            assertAll(
                    () -> assertNotEquals(original.getId(), modified.getId()),
                    () -> assertEquals("Modified Title", modified.getTitle()),
                    () -> assertEquals("Modified Description", modified.getDescription()),
                    () -> assertEquals(Status.DONE, modified.getStatus()),
                    () -> assertEquals(original.getCreatedAt(), modified.getCreatedAt())
            );
        }
    }

    @Nested
    @DisplayName("Equals and HashCode Tests")
    class EqualsAndHashCodeTests {

        @Test
        @DisplayName("Should be equal when IDs are same")
        void shouldBeEqualWhenIdsAreSame() {
            UUID sameId = UUID.randomUUID();

            Task task1 = new Task.Builder()
                    .id(sameId)
                    .title("Task 1")
                    .build();

            Task task2 = new Task.Builder()
                    .id(sameId)
                    .title("Task 2") // Different title
                    .status(Status.DONE) // Different status
                    .build();

            assertAll(
                    () -> assertEquals(task1, task2),
                    () -> assertEquals(task1.hashCode(), task2.hashCode())
            );
        }

        @Test
        @DisplayName("Should not be equal when IDs are different")
        void shouldNotBeEqualWhenIdsAreDifferent() {
            Task task1 = new Task.Builder()
                    .title(testTitle)
                    .build();

            Task task2 = new Task.Builder()
                    .title(testTitle)
                    .build();

            assertNotEquals(task1, task2);
        }

        @Test
        @DisplayName("Should not be equal to null")
        void shouldNotBeEqualToNull() {
            Task task = new Task.Builder()
                    .title(testTitle)
                    .build();

            assertNotEquals(null, task);
        }
    }

    @Nested
    @DisplayName("JSON Serialization/Deserialization Tests")
    class JsonTests {

        private final ObjectMapper objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .registerModule(new Jdk8Module());

        @Test
        @DisplayName("Should serialize and deserialize correctly")
        void shouldSerializeAndDeserialize() throws Exception {
            Task original = new Task.Builder()
                    .id(testId)
                    .title(testTitle)
                    .description(testDescription)
                    .status(Status.IN_PROGRESS)
                    .createdAt(testCreatedAt)
                    .dueDate(testDueDate)
                    .build();

            String json = objectMapper.writeValueAsString(original);
            Task deserialized = objectMapper.readValue(json, Task.class);

            assertAll(
                    () -> assertEquals(original.getId(), deserialized.getId()),
                    () -> assertEquals(original.getTitle(), deserialized.getTitle()),
                    () -> assertEquals(original.getDescription(), deserialized.getDescription()),
                    () -> assertEquals(original.getStatus(), deserialized.getStatus()),
                    () -> assertEquals(original.getCreatedAt(), deserialized.getCreatedAt()),
                    () -> assertEquals(original.getDueDate(), deserialized.getDueDate())
            );
        }

        @Test
        @DisplayName("Should deserialize using builder pattern")
        void shouldDeserializeUsingBuilder() throws Exception {
            String json = String.format(
                    "{\"id\":\"%s\",\"title\":\"%s\",\"description\":\"%s\",\"status\":\"IN_PROGRESS\",\"createdAt\":\"%s\",\"dueDate\":\"%s\"}",
                    testId, testTitle, testDescription, testCreatedAt, testDueDate
            );

            Task task = objectMapper.readValue(json, Task.class);

            assertAll(
                    () -> assertEquals(testId, task.getId()),
                    () -> assertEquals(testTitle, task.getTitle()),
                    () -> assertEquals(testDescription, task.getDescription()),
                    () -> assertEquals(Status.IN_PROGRESS, task.getStatus()),
                    () -> assertEquals(testCreatedAt, task.getCreatedAt()),
                    () -> assertEquals(testDueDate, task.getDueDate().orElse(null))
            );
        }
    }

    @Nested
    @DisplayName("ToString Tests")
    class ToStringTests {

        @Test
        @DisplayName("Should contain all fields in toString")
        void shouldContainAllFields() {
            Task task = new Task.Builder()
                    .id(testId)
                    .title(testTitle)
                    .description(testDescription)
                    .status(Status.IN_PROGRESS)
                    .createdAt(testCreatedAt)
                    .dueDate(testDueDate)
                    .build();

            String toString = task.toString();

            assertAll(
                    () -> assertTrue(toString.contains(testId.toString())),
                    () -> assertTrue(toString.contains(testTitle)),
                    () -> assertTrue(toString.contains(testDescription)),
                    () -> assertTrue(toString.contains("IN_PROGRESS")),
                    () -> assertTrue(toString.contains(testCreatedAt.toString())),
                    () -> assertTrue(toString.contains(testDueDate.toString()))
            );
        }

        @Test
        @DisplayName("Should handle null dueDate in toString")
        void shouldHandleNullDueDate() {
            Task task = new Task.Builder()
                    .title(testTitle)
                    .build();

            String toString = task.toString();
            assertTrue(toString.contains("dueDate=null"));
        }
    }
}