
package in.kajalCoder.taskflow.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import in.kajalCoder.taskflow.enums.TaskPriority;
import in.kajalCoder.taskflow.enums.TaskStatus;
import in.kajalCoder.taskflow.service.TaskService;

@Controller
public class HomeController {

        private final TaskService taskService;

        public HomeController(TaskService taskService) {
                this.taskService = taskService;
        }

        @GetMapping({ "/", "/dashboard" })
        public String dashboard(Model model) {

                // Task statistics
                long totalTasks = taskService.getTotalTasksCount();

                long todoTasks = taskService.getTasksCountByStatus(TaskStatus.TODO);

                long inProgressTasks = taskService.getTasksCountByStatus(TaskStatus.IN_PROGRESS);

                long completedTasks = taskService.getTasksCountByStatus(TaskStatus.COMPLETED);

                model.addAttribute("totalTasks", totalTasks);
                model.addAttribute("inProgressTask", todoTasks);
                model.addAttribute("inProgressTasks", inProgressTasks);
                model.addAttribute("completedTasks", completedTasks);

                // Priority statistics
                long highPriorityTasks = taskService.getTasksCountByPriority(TaskPriority.HIGH);

                long mediumPriorityTasks = taskService.getTasksCountByPriority(TaskPriority.MEDIUM);

                long lowPriorityTasks = taskService.getTasksCountByPriority(TaskPriority.LOW);

                model.addAttribute("highPriorityTasks", highPriorityTasks);
                model.addAttribute("mediumPriorityTasks", mediumPriorityTasks);
                model.addAttribute("lowPriorityTasks", lowPriorityTasks);

                // Overdue and recent tasks
                model.addAttribute("overdueTasks", taskService.getOverdueTasksCount());
                model.addAttribute("recentTasks", taskService.getRecentTasks());

                // Productivity percentage
                int completionPercentage = totalTasks == 0
                                ? 0
                                : (int) Math.round(completedTasks * 100.0 / totalTasks);

                model.addAttribute("completionPercentage", completionPercentage);

                // Priority percentages
                int highPriorityPercentage = totalTasks == 0 ? 0
                                : (int) Math.round(highPriorityTasks * 100.0 / totalTasks);

                int mediumPriorityPercentage = totalTasks == 0 ? 0
                                : (int) Math.round(mediumPriorityTasks * 100.0 / totalTasks);

                int lowPriorityPercentage = totalTasks == 0 ? 0
                                : (int) Math.round(lowPriorityTasks * 100.0 / totalTasks);

                model.addAttribute("highPriorityPercentage", highPriorityPercentage);
                model.addAttribute("mediumPriorityPercentage", mediumPriorityPercentage);
                model.addAttribute("lowPriorityPercentage", lowPriorityPercentage);

                // Set active sidebar item
                model.addAttribute("activeSidebar", "dashboard");

                return "dashboard";
        }
}
