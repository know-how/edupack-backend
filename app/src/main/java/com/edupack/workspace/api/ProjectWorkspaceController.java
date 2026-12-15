package com.edupack.workspace.api;

import com.edupack.workspace.models.ProjectMilestone;
import com.edupack.workspace.models.ProjectRisk;
import com.edupack.workspace.models.ProjectTask;
import com.edupack.workspace.models.ProjectWorkspace;
import com.edupack.workspace.repositories.ProjectMilestoneRepository;
import com.edupack.workspace.repositories.ProjectRiskRepository;
import com.edupack.workspace.repositories.ProjectTaskRepository;
import com.edupack.workspace.repositories.ProjectWorkspaceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/v1/projects")
@RequiredArgsConstructor
public class ProjectWorkspaceController {

    private final ProjectWorkspaceRepository projectRepository;
    private final ProjectTaskRepository taskRepository;
    private final ProjectMilestoneRepository milestoneRepository;
    private final ProjectRiskRepository riskRepository;

    @GetMapping
    public List<ProjectWorkspace> projects() {
        return projectRepository.findByDeletedFalseOrderByIdDesc();
    }

    @PostMapping
    @Transactional
    public ProjectWorkspace createProject(@RequestBody ProjectWorkspace input) {
        String code = trim(input.getProjectCode());
        if (code == null) throw new IllegalArgumentException("Project code is required");
        if (projectRepository.existsByProjectCodeIgnoreCase(code)) {
            throw new IllegalArgumentException("A project with this code already exists");
        }
        input.setId(null);
        input.setProjectCode(code);
        input.setActive(true);
        input.setDeleted(false);
        if (input.getSpentAmount() == null) input.setSpentAmount(BigDecimal.ZERO);
        if (input.getBudgetAmount() == null) input.setBudgetAmount(BigDecimal.ZERO);
        return projectRepository.save(input);
    }

    @PutMapping("/{id}")
    @Transactional
    public ProjectWorkspace updateProject(@PathVariable Long id, @RequestBody ProjectWorkspace input) {
        ProjectWorkspace existing = projectRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Project not found"));
        String code = trim(input.getProjectCode());
        if (code == null) throw new IllegalArgumentException("Project code is required");
        if (projectRepository.existsByProjectCodeIgnoreCaseAndIdIsNot(code, id)) {
            throw new IllegalArgumentException("A project with this code already exists");
        }
        input.setId(existing.getId());
        input.setProjectCode(code);
        input.setDeleted(existing.isDeleted());
        return projectRepository.save(input);
    }

    @DeleteMapping("/{id}")
    @Transactional
    public void deleteProject(@PathVariable Long id) {
        ProjectWorkspace existing = projectRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Project not found"));
        existing.setDeleted(true);
        existing.setActive(false);
        projectRepository.save(existing);
    }

    @GetMapping("/tasks")
    public List<ProjectTask> tasks(@RequestParam(required = false) Long projectId) {
        return projectId == null
                ? taskRepository.findByDeletedFalseOrderByIdDesc()
                : taskRepository.findByProjectIdAndDeletedFalseOrderByIdDesc(projectId);
    }

    @PostMapping("/tasks")
    @Transactional
    public ProjectTask createTask(@RequestBody ProjectTask input) {
        requireProject(input.getProjectId());
        input.setId(null);
        input.setActive(true);
        input.setDeleted(false);
        return taskRepository.save(input);
    }

    @PutMapping("/tasks/{id}")
    @Transactional
    public ProjectTask updateTask(@PathVariable Long id, @RequestBody ProjectTask input) {
        ProjectTask existing = taskRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Task not found"));
        requireProject(input.getProjectId());
        input.setId(existing.getId());
        input.setDeleted(existing.isDeleted());
        return taskRepository.save(input);
    }

    @DeleteMapping("/tasks/{id}")
    @Transactional
    public void deleteTask(@PathVariable Long id) {
        ProjectTask existing = taskRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Task not found"));
        existing.setDeleted(true);
        existing.setActive(false);
        taskRepository.save(existing);
    }

    @GetMapping("/milestones")
    public List<ProjectMilestone> milestones(@RequestParam(required = false) Long projectId) {
        return projectId == null
                ? milestoneRepository.findByDeletedFalseOrderByIdDesc()
                : milestoneRepository.findByProjectIdAndDeletedFalseOrderByIdDesc(projectId);
    }

    @PostMapping("/milestones")
    @Transactional
    public ProjectMilestone createMilestone(@RequestBody ProjectMilestone input) {
        requireProject(input.getProjectId());
        input.setId(null);
        input.setActive(true);
        input.setDeleted(false);
        return milestoneRepository.save(input);
    }

    @PutMapping("/milestones/{id}")
    @Transactional
    public ProjectMilestone updateMilestone(@PathVariable Long id, @RequestBody ProjectMilestone input) {
        ProjectMilestone existing = milestoneRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Milestone not found"));
        requireProject(input.getProjectId());
        input.setId(existing.getId());
        input.setDeleted(existing.isDeleted());
        return milestoneRepository.save(input);
    }

    @DeleteMapping("/milestones/{id}")
    @Transactional
    public void deleteMilestone(@PathVariable Long id) {
        ProjectMilestone existing = milestoneRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Milestone not found"));
        existing.setDeleted(true);
        existing.setActive(false);
        milestoneRepository.save(existing);
    }

    @GetMapping("/risks")
    public List<ProjectRisk> risks(@RequestParam(required = false) Long projectId) {
        return projectId == null
                ? riskRepository.findByDeletedFalseOrderByIdDesc()
                : riskRepository.findByProjectIdAndDeletedFalseOrderByIdDesc(projectId);
    }

    @PostMapping("/risks")
    @Transactional
    public ProjectRisk createRisk(@RequestBody ProjectRisk input) {
        requireProject(input.getProjectId());
        input.setId(null);
        input.setActive(true);
        input.setDeleted(false);
        input.setRiskScore(score(input.getLikelihood(), input.getImpact()));
        return riskRepository.save(input);
    }

    @PutMapping("/risks/{id}")
    @Transactional
    public ProjectRisk updateRisk(@PathVariable Long id, @RequestBody ProjectRisk input) {
        ProjectRisk existing = riskRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Project risk not found"));
        requireProject(input.getProjectId());
        input.setId(existing.getId());
        input.setDeleted(existing.isDeleted());
        input.setRiskScore(score(input.getLikelihood(), input.getImpact()));
        return riskRepository.save(input);
    }

    @DeleteMapping("/risks/{id}")
    @Transactional
    public void deleteRisk(@PathVariable Long id) {
        ProjectRisk existing = riskRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Project risk not found"));
        existing.setDeleted(true);
        existing.setActive(false);
        riskRepository.save(existing);
    }

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard() {
        List<ProjectWorkspace> projects = projectRepository.findByDeletedFalseOrderByIdDesc();
        List<ProjectTask> tasks = taskRepository.findByDeletedFalseOrderByIdDesc();
        List<ProjectMilestone> milestones = milestoneRepository.findByDeletedFalseOrderByIdDesc();
        List<ProjectRisk> risks = riskRepository.findByDeletedFalseOrderByIdDesc();

        BigDecimal budget = projects.stream()
                .map(ProjectWorkspace::getBudgetAmount)
                .filter(value -> value != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal spent = projects.stream()
                .map(ProjectWorkspace::getSpentAmount)
                .filter(value -> value != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long overdueTasks = tasks.stream()
                .filter(task -> task.getDueDate() != null
                        && task.getDueDate().isBefore(LocalDate.now())
                        && !"DONE".equalsIgnoreCase(value(task.getStatus(), "")))
                .count();

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("totalProjects", projects.size());
        payload.put("activeProjects", projects.stream()
                .filter(project -> !"COMPLETED".equalsIgnoreCase(value(project.getStatus(), ""))
                        && !"CANCELLED".equalsIgnoreCase(value(project.getStatus(), "")))
                .count());
        payload.put("projectsByStatus", projects.stream()
                .collect(Collectors.groupingBy(
                        project -> value(project.getStatus(), "PLANNING"),
                        LinkedHashMap::new,
                        Collectors.counting())));
        payload.put("totalTasks", tasks.size());
        payload.put("openTasks", tasks.stream()
                .filter(task -> !"DONE".equalsIgnoreCase(value(task.getStatus(), "")))
                .count());
        payload.put("overdueTasks", overdueTasks);
        payload.put("totalMilestones", milestones.size());
        payload.put("completedMilestones", milestones.stream()
                .filter(milestone -> "COMPLETED".equalsIgnoreCase(value(milestone.getStatus(), "")))
                .count());
        payload.put("totalRisks", risks.size());
        payload.put("highRisks", risks.stream()
                .filter(risk -> risk.getRiskScore() != null && risk.getRiskScore() >= 12)
                .count());
        payload.put("totalBudget", budget);
        payload.put("totalSpent", spent);
        payload.put("remainingBudget", budget.subtract(spent));
        return payload;
    }

    private void requireProject(Long projectId) {
        if (projectId == null || !projectRepository.existsById(projectId)) {
            throw new IllegalArgumentException("Select a valid project");
        }
    }

    private int score(String likelihood, String impact) {
        return severity(likelihood) * severity(impact);
    }

    private int severity(String raw) {
        return switch (value(raw, "MEDIUM").toUpperCase(Locale.ROOT)) {
            case "CRITICAL" -> 4;
            case "HIGH" -> 3;
            case "LOW" -> 1;
            default -> 2;
        };
    }

    private String value(String raw, String fallback) {
        return raw == null || raw.isBlank() ? fallback : raw.trim();
    }

    private String trim(String raw) {
        String value = raw == null ? null : raw.trim();
        return value == null || value.isEmpty() ? null : value;
    }
}
