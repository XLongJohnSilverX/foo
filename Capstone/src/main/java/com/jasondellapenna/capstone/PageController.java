package com.jasondellapenna.capstone;

import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import jakarta.transaction.Transactional;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class PageController {

    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final WorkItemRepository workItemRepository;

    public PageController(UserRepository userRepository,
                          ProjectRepository projectRepository,
                          WorkItemRepository workItemRepository) {
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
        this.workItemRepository = workItemRepository;
    }

    private User getCurrentUser(Principal principal) {
        return userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + principal.getName()));
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/")
    public String home(Model model, Principal principal) {
        User currentUser = getCurrentUser(principal);
        List<Project> projects = projectRepository.findAllByOrderByDueAtAsc();
        List<WorkItem> workItems = workItemRepository.findAllByOrderByDueAtAsc();
        List<User> users = userRepository.findAll();

        long workingCount = projects.stream()
                .filter(p -> p.getStatus() == WorkItemStatus.WORKING)
                .count();
        long completeCount = projects.stream()
                .filter(p -> p.getStatus() == WorkItemStatus.COMPLETE)
                .count();

        model.addAttribute("username", currentUser.getUsername());
        model.addAttribute("projects", projects);
        model.addAttribute("workItems", workItems);
        model.addAttribute("users", users);
        model.addAttribute("statuses", WorkItemStatus.values());
        model.addAttribute("workItemTypes", WorkItemType.values());
        model.addAttribute("totalCount", projects.size());
        model.addAttribute("workingCount", workingCount);
        model.addAttribute("completeCount", completeCount);

        return "home";
    }

    @PostMapping("/items")
    public String createItem(@RequestParam(defaultValue = "TASK") String kind,
                             @RequestParam String title,
                             @RequestParam(required = false) String description,
                             @RequestParam(defaultValue = "NOT_STARTED") WorkItemStatus status,
                             @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                             @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDate,
                             @RequestParam(required = false) String assigneeUsername,
                             @RequestParam(required = false) Long projectId,
                             Principal principal) {
        User currentUser = getCurrentUser(principal);
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime dueAt = dueDate != null ? dueDate.atStartOfDay() : null;

        if ("PROJECT".equalsIgnoreCase(kind)) {
            LocalDateTime startAt = startDate != null ? startDate.atStartOfDay() : now;
            Project project = new Project(
                    title.trim(),
                    description,
                    startAt,
                    dueAt,
                    now,
                    status,
                    currentUser
            );
            projectRepository.save(project);
        } else {
            User assignee = (assigneeUsername != null && !assigneeUsername.isBlank())
                    ? userRepository.findByUsername(assigneeUsername).orElse(currentUser)
                    : currentUser;

            Project selectedProject = (projectId != null)
                    ? projectRepository.findById(projectId).orElse(null)
                    : null;

            WorkItem item;
            if ("BUG".equalsIgnoreCase(kind)) {
                item = new Bug(
                        title.trim(),
                        description,
                        now,
                        dueAt,
                        now,
                        currentUser,
                        assignee,
                        status,
                        selectedProject
                );
            } else {
                item = new Task(
                        title.trim(),
                        description,
                        now,
                        dueAt,
                        now,
                        currentUser,
                        assignee,
                        status,
                        selectedProject
                );
            }
            workItemRepository.save(item);
        }

        return "redirect:/";
    }

    @GetMapping("/projects/{id}")
    public String projectDetail(@PathVariable Long id, Model model, Principal principal) {
        User currentUser = getCurrentUser(principal);
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found"));

        List<WorkItem> projectItems = workItemRepository.findByProject(project);

        model.addAttribute("username", currentUser.getUsername());
        model.addAttribute("project", project);
        model.addAttribute("projectItems", projectItems);
        model.addAttribute("statuses", WorkItemStatus.values());
        return "project-detail";
    }

    @PostMapping("/projects/{id}/update")
    public String updateProject(@PathVariable Long id,
                                @RequestParam String title,
                                @RequestParam(required = false) String description,
                                @RequestParam WorkItemStatus status,
                                @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                                @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDate,
                                Principal principal) {
        getCurrentUser(principal);
        projectRepository.findById(id).ifPresent(project -> {
            project.setTitle(title.trim());
            project.setDescription(description);
            project.setStatus(status);
            if (startDate != null) {
                project.setStartAt(startDate.atStartOfDay());
            }
            project.setDueAt(dueDate != null ? dueDate.atStartOfDay() : null);
            project.setUpdatedAt(LocalDateTime.now());
            projectRepository.save(project);
        });

        return "redirect:/projects/" + id;
    }

    @PostMapping("/projects/{id}/status")
    public String updateStatus(@PathVariable Long id,
                               @RequestParam WorkItemStatus status,
                               Principal principal) {
        getCurrentUser(principal);
        projectRepository.findById(id).ifPresent(project -> {
            project.setStatus(status);
            project.setUpdatedAt(LocalDateTime.now());
            projectRepository.save(project);
        });

        return "redirect:/";
    }

    @PostMapping("/projects/{id}/delete")
    @Transactional
    public String deleteProject(@PathVariable Long id, Principal principal) {
        getCurrentUser(principal);
        projectRepository.findById(id).ifPresent(project -> {
            List<WorkItem> linkedItems = workItemRepository.findByProject(project);
            for (WorkItem item : linkedItems) {
                item.setProject(null);
            }
            workItemRepository.saveAll(linkedItems);
            projectRepository.delete(project);
        });

        return "redirect:/";
    }

    @GetMapping("/items/{id}")
    public String workItemDetail(@PathVariable Long id, Model model, Principal principal) {
        User currentUser = getCurrentUser(principal);
        WorkItem item = workItemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Work item not found"));

        model.addAttribute("username", currentUser.getUsername());
        model.addAttribute("item", item);
        model.addAttribute("projects", projectRepository.findAllByOrderByDueAtAsc());
        model.addAttribute("users", userRepository.findAll());
        model.addAttribute("statuses", WorkItemStatus.values());
        model.addAttribute("workItemTypes", WorkItemType.values());
        return "item-detail";
    }

    @PostMapping("/items/{id}/update")
    public String updateWorkItem(@PathVariable Long id,
                                 @RequestParam String title,
                                 @RequestParam(required = false) String description,
                                 @RequestParam(name = "type") String kind,
                                 @RequestParam WorkItemStatus status,
                                 @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDate,
                                 @RequestParam(required = false) Long projectId,
                                 @RequestParam(required = false) String assigneeUsername,
                                 Principal principal) {
        User currentUser = getCurrentUser(principal);
        workItemRepository.findById(id).ifPresent(item -> {
            item.setTitle(title.trim());
            item.setDescription(description);
            item.setStatus(status);
            item.setDueAt(dueDate != null ? dueDate.atStartOfDay() : null);
            item.setUpdatedAt(LocalDateTime.now());

            Project selectedProject = (projectId != null)
                    ? projectRepository.findById(projectId).orElse(null)
                    : null;
            item.setProject(selectedProject);

            if (assigneeUsername != null && !assigneeUsername.isBlank()) {
                userRepository.findByUsername(assigneeUsername).ifPresent(item::setAssignee);
            }
            workItemRepository.save(item);
        });

        return "redirect:/items/" + id;
    }

    @PostMapping("/items/{id}/delete")
    public String deleteWorkItem(@PathVariable Long id, Principal principal) {
        getCurrentUser(principal);
        workItemRepository.findById(id).ifPresent(workItemRepository::delete);
        return "redirect:/";
    }
    @GetMapping("/reports")
    public String reports(Model model, Principal principal) {
        User currentUser = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));

        List<Project> projects = projectRepository.findAll();
        List<WorkItem> items = workItemRepository.findAll();

        long taskCount = items.stream()
                .filter(item -> "TASK".equalsIgnoreCase(item.getItemType()))
                .count();
        long bugCount = items.stream()
                .filter(item -> "BUG".equalsIgnoreCase(item.getItemType()))
                .count();

        long openTaskCount = items.stream()
                .filter(item -> "TASK".equalsIgnoreCase(item.getItemType())
                        && item.getStatus() != WorkItemStatus.COMPLETE)
                .count();
        long openBugCount = items.stream()
                .filter(item -> "BUG".equalsIgnoreCase(item.getItemType())
                        && item.getStatus() != WorkItemStatus.COMPLETE)
                .count();

        long overdueCount = items.stream()
                .filter(item -> item.getDueAt() != null
                        && item.getDueAt().isBefore(LocalDateTime.now())
                        && item.getStatus() != WorkItemStatus.COMPLETE)
                .count();

        List<ProjectProgressRow> projectRows = projects.stream()
                .map(project -> {
                    List<WorkItem> linked = items.stream()
                            .filter(item -> item.getProject() != null
                                    && project.getId().equals(item.getProject().getId()))
                            .toList();
                    int total = linked.size();
                    int completed = (int) linked.stream()
                            .filter(item -> item.getStatus() == WorkItemStatus.COMPLETE)
                            .count();
                    int inProgress = (int) linked.stream()
                            .filter(item -> item.getStatus() == WorkItemStatus.WORKING)
                            .count();
                    int bugs = (int) linked.stream()
                            .filter(item -> "BUG".equalsIgnoreCase(item.getItemType()))
                            .count();
                    int percentComplete = total == 0 ? 0 : (int) Math.round((completed * 100.0) / total);
                    return new ProjectProgressRow(
                            project.getId(),
                            project.getTitle(),
                            project.getStatus(),
                            total,
                            inProgress,
                            completed,
                            bugs,
                            percentComplete
                    );
                })
                .sorted(Comparator.comparing(ProjectProgressRow::title, String.CASE_INSENSITIVE_ORDER))
                .toList();

        Map<String, WorkloadRow> workloadMap = new LinkedHashMap<>();
        for (User user : userRepository.findAll()) {
            workloadMap.put(user.getUsername(), new WorkloadRow(user.getUsername(), 0, 0, 0, 0, 0));
        }

        for (WorkItem item : items) {
            String assigneeName = item.getAssignee() != null ? item.getAssignee().getUsername() : "Unassigned";
            WorkloadRow current = workloadMap.getOrDefault(
                    assigneeName, new WorkloadRow(assigneeName, 0, 0, 0, 0, 0));

            boolean isBug = "BUG".equalsIgnoreCase(item.getItemType());
            boolean isTask = "TASK".equalsIgnoreCase(item.getItemType());
            boolean isComplete = item.getStatus() == WorkItemStatus.COMPLETE;
            boolean isActive = !isComplete;

            workloadMap.put(assigneeName, new WorkloadRow(
                    current.assignee(),
                    current.totalItems() + 1,
                    current.activeItems() + (isActive ? 1 : 0),
                    current.completedItems() + (isComplete ? 1 : 0),
                    current.tasks() + (isTask ? 1 : 0),
                    current.bugs() + (isBug ? 1 : 0)
            ));
        }

        List<WorkloadRow> workloadRows = workloadMap.values().stream()
                .filter(row -> row.totalItems() > 0 || !"Unassigned".equals(row.assignee()))
                .toList();

        model.addAttribute("username", currentUser.getUsername());
        model.addAttribute("totalItems", items.size());
        model.addAttribute("taskCount", taskCount);
        model.addAttribute("bugCount", bugCount);
        model.addAttribute("openTaskCount", openTaskCount);
        model.addAttribute("openBugCount", openBugCount);
        model.addAttribute("overdueCount", overdueCount);
        model.addAttribute("projectRows", projectRows);
        model.addAttribute("workloadRows", workloadRows);
        return "reports";
    }

    public record ProjectProgressRow(
            Long id,
            String title,
            WorkItemStatus status,
            int totalItems,
            int inProgressItems,
            int completedItems,
            int bugItems,
            int percentComplete
    ) {
    }

    public record WorkloadRow(
            String assignee,
            int totalItems,
            int activeItems,
            int completedItems,
            int tasks,
            int bugs
    ) {
    }
}