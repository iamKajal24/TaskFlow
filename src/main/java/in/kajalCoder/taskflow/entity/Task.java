
package in.kajalCoder.taskflow.entity;

//  JPA annotations for mapping this Java class to a MySQL table.
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

import in.kajalCoder.taskflow.enums.TaskPriority;
import in.kajalCoder.taskflow.enums.TaskStatus;

//  Each Task object represents one task record in the database.
@Entity
@Table(name = "tasks")
public class Task {

    // Primary key; MySQL generates a unique ID for each task.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Task title is mandatory and limited to 150 characters.
    @Column(nullable = false, length = 150)
    private String title;

    // Optional detailed description of the task.
    @Column(columnDefinition = "TEXT")
    private String description;

    // Store task status, such as TODO, IN_PROGRESS, or COMPLETED.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TaskStatus status = TaskStatus.TODO;

    // Store task priority as a readable string in MySQL.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TaskPriority priority = TaskPriority.MEDIUM;

    // Optional deadline for completing the task.
    private LocalDate dueDate;

    // Record when the task was created.
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Record the most recent update time.
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    // JPA requires a no-argument constructor.
    public Task() {
    }

    // Set timestamps automatically before inserting a new task.
    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    // Refresh the update timestamp before updating an existing task.
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Getters and setters allow other backend layers to access fields.
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public TaskPriority getPriority() {
        return priority;
    }

    public void setPriority(TaskPriority priority) {
        this.priority = priority;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
