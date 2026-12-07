package in.kajalCoder.taskflow.service.implementation;

import java.time.LocalDate;
import java.util.List;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import in.kajalCoder.taskflow.entity.Task;
import in.kajalCoder.taskflow.enums.TaskPriority;
import in.kajalCoder.taskflow.enums.TaskStatus;
import in.kajalCoder.taskflow.exception.TaskNotFoundException;
import in.kajalCoder.taskflow.repository.TaskRepository;
import in.kajalCoder.taskflow.service.TaskService;

@Service
public class TaskServiceImplementation implements TaskService {

    // Repository dependency ko final rakhte hain.
    private final TaskRepository taskRepository;

    public TaskServiceImplementation(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    @Cacheable(value = "tasks", key = "'all'")
    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    @Override
    // @CacheEvict(value = "tasks", allEntries = true)
    @CacheEvict(value = { "tasks", "dashboard" }, allEntries = true)
    public Task saveTask(Task task) {
        return taskRepository.save(task);
    }

    @Override
    @Cacheable(value = "tasks", key = "#id")
    public Task getTaskById(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException("Task Not Found with id : " + id));
    }

    @Override
    // @CacheEvict(value = "tasks", key = "#id")
    // @CacheEvict(value = "tasks", allEntries = true)
    // @CacheEvict(value = { "tasks", "dashboard" }, allEntries = true)
    @Caching(evict = {
            @CacheEvict(value = "tasks", key = "#id"),
            @CacheEvict(value = "tasks", key = "'all'"),
            @CacheEvict(value = "tasks", key = "'totalTasks'"),
            @CacheEvict(value = "dashboard", allEntries = true)
    })
    public void deleteTask(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new TaskNotFoundException(
                    "Task not found with id : " + id);
        }
        taskRepository.deleteById(id);
    }

    @Override
    // @CacheEvict(value = "tasks", key = "#id")
    // @CacheEvict(value = "tasks", allEntries = true)
    // @CacheEvict(value = { "tasks", "dashboard" }, allEntries = true)
    @Caching(evict = {
            @CacheEvict(value = "tasks", key = "#id"),
            @CacheEvict(value = "tasks", key = "'all'"),
            @CacheEvict(value = "dashboard", allEntries = true)
    })
    public Task updateTask(Long id, Task updatedTask) {
        Task existingTask = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException("Task not found with id : " + id));

        existingTask.setTitle(updatedTask.getTitle());
        existingTask.setDescription(updatedTask.getDescription());
        existingTask.setStatus(updatedTask.getStatus());
        existingTask.setPriority(updatedTask.getPriority());
        existingTask.setDueDate(updatedTask.getDueDate());

        return taskRepository.save(existingTask);
    }

    @Override
    @Cacheable(value = "tasks", key = "'totalTasks'", sync = true)
    public long getTotalTasksCount() {
        return taskRepository.count();
    }

    @Override
    @Cacheable(value = "dashboard", key = "'status-' + #status")
    public long getTasksCountByStatus(TaskStatus status) {
        return taskRepository.countByStatus(status);
    }

    @Override
    @Cacheable(value = "dashboard", key = "'priority-' + #priority")
    public long getTasksCountByPriority(TaskPriority priority) {
        return taskRepository.countByPriority(priority);
    }

    @Override
    @Cacheable(value = "dashboard", key = "'overdueTasks'")
    public long getOverdueTasksCount() {
        return taskRepository.countByDueDateBeforeAndStatusNot(
                LocalDate.now(),
                TaskStatus.COMPLETED);
    }

    @Override
    @Cacheable(value = "dashboard", key = "'recentTasks'")
    public List<Task> getRecentTasks() {
        return taskRepository.findTop5ByOrderByCreatedAtDesc();
    }

    @Override
    public List<Task> getUpcomingTasks() {
        return taskRepository.findByStatusNotAndDueDateGreaterThanEqualOrderByDueDateAsc(
                TaskStatus.COMPLETED,
                LocalDate.now());
    }

    @Override
    public List<Task> getCompletedTasks() {
        return taskRepository.findByStatusOrderByUpdatedAtDesc(
                TaskStatus.COMPLETED);
    }

    @Override
    public List<Task> searchTasks(String keyword) {
        return taskRepository
                .findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(keyword, keyword);
    }

    @Override
    public Page<Task> getUpcomingTasks(TaskStatus status, LocalDate dueDate, Pageable pageable) {
        return taskRepository.findByStatusNotAndDueDateGreaterThanEqual(
                status,
                dueDate,
                pageable);
    }

    @Override
    public Page<Task> getCompletedTasks(TaskStatus status, Pageable pageable) {
        return taskRepository.findByStatus(
                status,
                pageable);
    }

    @Override
    public Page<Task> searchTasks(String keyword, Pageable pageable) {
        return taskRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                keyword,
                keyword,
                pageable);
    }

    @Override
    public Page<Task> getAllTasks(Pageable pageable) {
        return taskRepository.findAll(pageable);
    }

}
