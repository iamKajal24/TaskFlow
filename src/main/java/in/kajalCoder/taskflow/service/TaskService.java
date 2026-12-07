
package in.kajalCoder.taskflow.service;

import in.kajalCoder.taskflow.entity.Task;
import in.kajalCoder.taskflow.enums.TaskPriority;
import in.kajalCoder.taskflow.enums.TaskStatus;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TaskService {

    List<Task> getAllTasks();

    Task saveTask(Task task);

    Task getTaskById(Long id);

    void deleteTask(Long id);

    Task updateTask(Long id, Task task);

    // Dashboard statistics
    long getTotalTasksCount();

    long getTasksCountByStatus(TaskStatus status);

    long getTasksCountByPriority(TaskPriority priority);

    long getOverdueTasksCount();

    List<Task> getRecentTasks();

    // upcoming tasks and overdue tasks

    List<Task> getUpcomingTasks();

    // completed tasks

    List<Task> getCompletedTasks();

    // search tasks by title or description
    List<Task> searchTasks(String keyword);

    // pagination for upcoming tasks

    Page<Task> getUpcomingTasks(TaskStatus status, LocalDate dueDate, Pageable pageable);

    // pagination for completed tasks

    Page<Task> getCompletedTasks(TaskStatus status, Pageable pageable);

    // pagination for search tasks

    Page<Task> searchTasks(String keyword, Pageable pageable);

    Page<Task> getAllTasks(Pageable pageable);
}
