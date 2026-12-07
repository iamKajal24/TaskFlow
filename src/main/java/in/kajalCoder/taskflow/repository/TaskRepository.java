
package in.kajalCoder.taskflow.repository;

import in.kajalCoder.taskflow.entity.Task;
import in.kajalCoder.taskflow.enums.TaskPriority;
import in.kajalCoder.taskflow.enums.TaskStatus;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {

        // Spring Data JPA save, findAll, findById, deleteById,count
        // jaise methods automatically provide karta hai.

        // Task: Entity class jiske records manage karne hain.
        // Long: Task ke primary key (id) ka data type.

        // Count tasks by status: TODO, IN_PROGRESS, COMPLETED
        long countByStatus(TaskStatus status);

        // Count tasks by priority: HIGH, MEDIUM, LOW
        long countByPriority(TaskPriority priority);

        // Count overdue tasks that are not completed
        long countByDueDateBeforeAndStatusNot(
                        LocalDate date,
                        TaskStatus status);

        // Get the five most recently created tasks
        List<Task> findTop5ByOrderByCreatedAtDesc();

        // for upcoming tasks and overdue tasks
        List<Task> findByStatusNotAndDueDateGreaterThanEqualOrderByDueDateAsc(
                        TaskStatus status,
                        LocalDate dueDate);

        // completed tasks
        List<Task> findByStatusOrderByUpdatedAtDesc(TaskStatus status);

        // search tasks by title or description
        List<Task> findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                        String titleKeyword,
                        String descriptionKeyword);

        // pagination upcoming tasks
        Page<Task> findByStatusNotAndDueDateGreaterThanEqual(
                        TaskStatus status,
                        LocalDate dueDate,
                        Pageable pageable);

        // Paginated completed tasks
        Page<Task> findByStatus(
                        TaskStatus status,
                        Pageable pageable);

        // Paginated search by title or description
        Page<Task> findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                        String titleKeyword,
                        String descriptionKeyword,
                        Pageable pageable);

}
