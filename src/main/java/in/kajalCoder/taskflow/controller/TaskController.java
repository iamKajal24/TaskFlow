package in.kajalCoder.taskflow.controller;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import in.kajalCoder.taskflow.dto.TaskRequest;
import in.kajalCoder.taskflow.entity.Task;
import in.kajalCoder.taskflow.service.TaskService;
import jakarta.validation.Valid;
import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import in.kajalCoder.taskflow.enums.TaskStatus;

@Controller
@RequestMapping("/tasks")
public class TaskController {

    // Repository dependency ko final rakhte hain.
    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    // Database se tasks lekar page ko provide karta hai.
    @GetMapping
    public String getAllTasks(
            @RequestParam(value = "filter", required = false, defaultValue = "all") String filter,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "sort", defaultValue = "newest") String sort,
            Model model) {

        // Pagination ke liye page size define karte hain.
        // int pageSize = 10;

        // Pageable pageable = PageRequest.of(
        // Math.max(page, 0),
        // pageSize,
        // Sort.by("createdAt").descending());

        int pageSize = 10;

        // Sorting logic
        Sort sorting = switch (sort) {

            case "oldest" ->
                Sort.by("createdAt").ascending();

            case "due-earliest" ->
                Sort.by("dueDate").ascending()
                        .and(Sort.by("createdAt").descending());

            case "due-latest" ->
                Sort.by("dueDate").descending()
                        .and(Sort.by("createdAt").descending());

            case "priority" ->
                org.springframework.data.jpa.domain.JpaSort.unsafe(
                        Sort.Direction.DESC,
                        "CASE WHEN priority = 'HIGH' THEN 3 " +
                                "WHEN priority = 'MEDIUM' THEN 2 " +
                                "WHEN priority = 'LOW' THEN 1 ELSE 0 END");

            default -> {
                sort = "newest";
                yield Sort.by("createdAt").descending();
            }
        };

        // Pageable
        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                pageSize,
                sorting);

        Page<Task> tasksPage;

        // filter ke basis par tasks ko fetch karta hai.

        switch (filter) {
            case "upcoming":
                // model.addAttribute("tasks", taskService.getUpcomingTasks());
                tasksPage = taskService.getUpcomingTasks(
                        TaskStatus.COMPLETED,
                        LocalDate.now(),
                        pageable);
                break;

            case "completed":
                // model.addAttribute("tasks", taskService.getCompletedTasks());
                tasksPage = taskService.getCompletedTasks(
                        TaskStatus.COMPLETED,
                        pageable);
                break;
            default:
                // model.addAttribute("tasks", taskService.getAllTasks());
                filter = "all";
                tasksPage = taskService.getAllTasks(pageable);
                break;
        }

        // Requested page agar available pages se bahar hai
        // to last valid page par redirect karo.
        if (tasksPage.getTotalPages() > 0
                && page >= tasksPage.getTotalPages()) {
            return "redirect:/tasks?filter=" + filter
                    + "&sort=" + sort
                    + "&page=" + (tasksPage.getTotalPages() - 1);
        }

        model.addAttribute("tasks", tasksPage.getContent());
        model.addAttribute("tasksPage", tasksPage);
        model.addAttribute("currentPage", tasksPage.getNumber());
        model.addAttribute("totalPages", tasksPage.getTotalPages());
        model.addAttribute("totalItems", tasksPage.getTotalElements());
        model.addAttribute("hasPrevious", tasksPage.hasPrevious());
        model.addAttribute("hasNext", tasksPage.hasNext());

        model.addAttribute("activeFilter", filter);

        model.addAttribute("sort", sort);
        // model.addAttribute("tasks", taskService.getAllTasks());

        String activePage = switch (filter) {

            case "upcoming" -> "upcoming";
            case "completed" -> "completed";
            default -> "tasks";
        };

        model.addAttribute("activePage", activePage);

        return "tasks/list";
    }

    // New task form display karta hai.
    @GetMapping("/new")
    public String showCreateTaskForm(Model model) {
        model.addAttribute("taskRequest", new TaskRequest());
        return "tasks/create";
    }

    // Submitted form ko receive karke task save karta hai.
    @PostMapping
    public String createTask(
            @Valid @ModelAttribute("taskRequest") TaskRequest taskRequest,
            BindingResult bindingResult,
            Model model) {

        if (bindingResult.hasErrors()) {
            return "tasks/create";
        }

        Task task = new Task();
        task.setTitle(taskRequest.getTitle());
        task.setDescription(taskRequest.getDescription());
        task.setStatus(taskRequest.getStatus());
        task.setPriority(taskRequest.getPriority());
        task.setDueDate(taskRequest.getDueDate());

        taskService.saveTask(task);

        return "redirect:/tasks";
    }

    // ID ke through task fetch karta hai.
    @GetMapping("/{id}")
    public String getTaskById(@PathVariable Long id, Model model) {

        Task task = taskService.getTaskById(id);

        model.addAttribute("task", task);

        return "tasks/details";
    }

    // show edit form
    @GetMapping("/{id}/edit")
    public String showEditTaskForm(@PathVariable Long id, Model model) {

        Task task = taskService.getTaskById(id);

        TaskRequest taskRequest = new TaskRequest();
        taskRequest.setTitle(task.getTitle());
        taskRequest.setDescription(task.getDescription());
        taskRequest.setStatus(task.getStatus());
        taskRequest.setPriority(task.getPriority());
        taskRequest.setDueDate(task.getDueDate());

        model.addAttribute("taskRequest", taskRequest);
        model.addAttribute("taskId", id);

        return "tasks/edit";
    }

    // updated form
    @PostMapping("/{id}/edit")
    public String updateTask(
            @PathVariable Long id,
            @Valid @ModelAttribute("taskRequest") TaskRequest taskRequest,
            BindingResult bindingResult,
            Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("taskId", id);
            return "tasks/edit";
        }

        Task updatedTask = new Task();
        updatedTask.setTitle(taskRequest.getTitle());
        updatedTask.setDescription(taskRequest.getDescription());
        updatedTask.setStatus(taskRequest.getStatus());
        updatedTask.setPriority(taskRequest.getPriority());
        updatedTask.setDueDate(taskRequest.getDueDate());

        taskService.updateTask(id, updatedTask);

        return "redirect:/tasks";
    }

    // delete
    @PostMapping("/{id}/delete")
    public String deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return "redirect:/tasks";
    }

    // search tasks by title or description
    @GetMapping("/search")
    public String searchTasks(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "sort", defaultValue = "newest") String sort,
            Model model) {

        if (keyword == null || keyword.isBlank()) {
            return "redirect:/tasks";
        }

        keyword = keyword.trim();

        int pageSize = 10;

        // Sorting logic
        Sort sorting = switch (sort) {

            case "oldest" ->
                Sort.by("createdAt").ascending();

            case "due-earliest" ->
                Sort.by("dueDate").ascending()
                        .and(Sort.by("createdAt").descending());

            case "due-latest" ->
                Sort.by("dueDate").descending()
                        .and(Sort.by("createdAt").descending());

            case "priority" ->
                org.springframework.data.jpa.domain.JpaSort.unsafe(
                        Sort.Direction.DESC,
                        "CASE WHEN priority = 'HIGH' THEN 3 " +
                                "WHEN priority = 'MEDIUM' THEN 2 " +
                                "WHEN priority = 'LOW' THEN 1 ELSE 0 END");

            default -> {
                sort = "newest";
                yield Sort.by("createdAt").descending();
            }
        };

        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                pageSize,
                sorting);

        Page<Task> tasksPage = taskService.searchTasks(keyword, pageable);

        if (tasksPage.getTotalPages() > 0
                && page >= tasksPage.getTotalPages()) {
            return "redirect:/tasks/search?keyword=" + keyword
                    + "&sort=" + sort
                    + "&page=" + (tasksPage.getTotalPages() - 1);
        }

        model.addAttribute("tasks", tasksPage.getContent());
        model.addAttribute("tasksPage", tasksPage);
        model.addAttribute("currentPage", tasksPage.getNumber());
        model.addAttribute("totalPages", tasksPage.getTotalPages());
        model.addAttribute("totalItems", tasksPage.getTotalElements());
        model.addAttribute("hasPrevious", tasksPage.hasPrevious());
        model.addAttribute("hasNext", tasksPage.hasNext());

        model.addAttribute("activeFilter", "search");
        model.addAttribute("activePage", "tasks");
        model.addAttribute("searchKeyword", keyword);

        model.addAttribute("sort", sort);

        return "tasks/list";
    }

    // @GetMapping("/test-server-error")
    // @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    // public String testServerError() {
    // throw new RuntimeException("Temporary test exception");
    // }

    // @GetMapping("/test-not-found")
    // public String testNotFound() {
    // throw new TaskNotFoundException("Task not found with id: 999999");
    // }
}
