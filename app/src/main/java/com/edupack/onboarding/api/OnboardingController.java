package com.edupack.onboarding.api;

import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.onboarding.model.HrOnboardingCase;
import com.edupack.onboarding.model.HrOnboardingTask;
import com.edupack.onboarding.repository.HrOnboardingCaseRepository;
import com.edupack.onboarding.repository.HrOnboardingTaskRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@RestController
@Tag(name = "Human Resource Onboarding")
@RequestMapping("/v1/hr/onboarding")
@RequiredArgsConstructor
public class OnboardingController {

    private final HrOnboardingCaseRepository caseRepository;
    private final HrOnboardingTaskRepository taskRepository;

    @GetMapping("/cases")
    @Transactional(readOnly = true)
    @Operation(summary = "List employee onboarding cases with checklist progress")
    public Map<String, Object> list(@RequestParam(required = false) String status,
                                    @RequestParam(required = false) String search) {
        String q = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);
        List<Map<String, Object>> cases = new ArrayList<>();
        for (HrOnboardingCase c : caseRepository.findByDeletedFalseOrderByIdDesc()) {
            if (status != null && !status.isBlank() && !"ALL".equalsIgnoreCase(status)
                    && !status.equalsIgnoreCase(c.getStatus())) {
                continue;
            }
            if (!q.isEmpty()) {
                String haystack = ((c.getEmployeeName() == null ? "" : c.getEmployeeName()) + " "
                        + (c.getEmployeeNumber() == null ? "" : c.getEmployeeNumber()) + " "
                        + (c.getPositionTitle() == null ? "" : c.getPositionTitle()) + " "
                        + (c.getDepartmentName() == null ? "" : c.getDepartmentName()) + " "
                        + (c.getVacancyTitle() == null ? "" : c.getVacancyTitle())).toLowerCase(Locale.ROOT);
                if (!haystack.contains(q)) {
                    continue;
                }
            }
            cases.add(caseMap(c, false));
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("cases", cases);
        result.put("summary", summary(cases));
        return result;
    }

    @GetMapping("/summary")
    @Transactional(readOnly = true)
    @Operation(summary = "Onboarding dashboard metrics")
    public Map<String, Object> summary() {
        List<Map<String, Object>> cases = caseRepository.findByDeletedFalseOrderByIdDesc().stream()
                .map(c -> caseMap(c, false)).toList();
        return summary(cases);
    }

    @GetMapping("/cases/{id}")
    @Transactional(readOnly = true)
    @Operation(summary = "Get onboarding case detail with tasks")
    public Map<String, Object> detail(@PathVariable Long id) {
        HrOnboardingCase onboardingCase = caseRepository.findById(id)
                .filter(c -> !c.isDeleted())
                .orElseThrow(() -> new RecordNotFoundException("Onboarding case not found: " + id));
        return caseMap(onboardingCase, true);
    }

    @PatchMapping("/tasks/{taskId}/status")
    @Transactional
    @Operation(summary = "Update an onboarding task status and recalculate case progress")
    public Map<String, Object> updateTaskStatus(@PathVariable Long taskId,
                                                @RequestBody Map<String, String> body) {
        HrOnboardingTask task = taskRepository.findById(taskId)
                .filter(t -> !t.isDeleted())
                .orElseThrow(() -> new RecordNotFoundException("Onboarding task not found: " + taskId));
        String status = body == null || body.get("status") == null ? "" : body.get("status").trim().toUpperCase(Locale.ROOT);
        if (!List.of("PENDING", "IN_PROGRESS", "COMPLETED").contains(status)) {
            status = "COMPLETED";
        }
        task.setStatus(status);
        task.setCompletedDate("COMPLETED".equals(status) ? LocalDate.now() : null);
        if (body != null && body.get("assignedTo") != null && !body.get("assignedTo").isBlank()) {
            task.setAssignedTo(body.get("assignedTo").trim());
        }
        taskRepository.save(task);
        HrOnboardingCase onboardingCase = caseRepository.findById(task.getCaseId())
                .orElseThrow(() -> new RecordNotFoundException("Onboarding case not found"));
        recalculate(onboardingCase);
        caseRepository.save(onboardingCase);
        return caseMap(onboardingCase, true);
    }

    private void recalculate(HrOnboardingCase onboardingCase) {
        List<HrOnboardingTask> tasks = taskRepository
                .findByCaseIdAndDeletedFalseOrderBySortOrderAscIdAsc(onboardingCase.getId());
        long completed = tasks.stream().filter(t -> "COMPLETED".equalsIgnoreCase(t.getStatus())).count();
        int progress = tasks.isEmpty() ? 0 : (int) Math.round((completed * 100.0) / tasks.size());
        onboardingCase.setProgress(progress);
        if (!tasks.isEmpty() && completed == tasks.size()) {
            onboardingCase.setStatus("COMPLETED");
            if (onboardingCase.getCompletedDate() == null) {
                onboardingCase.setCompletedDate(LocalDate.now());
            }
        } else if (progress > 0) {
            onboardingCase.setStatus("IN_PROGRESS");
            onboardingCase.setCompletedDate(null);
        } else {
            onboardingCase.setStatus("NOT_STARTED");
        }
    }

    private Map<String, Object> caseMap(HrOnboardingCase c, boolean includeTasks) {
        List<HrOnboardingTask> tasks = taskRepository
                .findByCaseIdAndDeletedFalseOrderBySortOrderAscIdAsc(c.getId());
        long completed = tasks.stream().filter(t -> "COMPLETED".equalsIgnoreCase(t.getStatus())).count();
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", c.getId());
        map.put("employeeId", c.getEmployeeId());
        map.put("employeeName", c.getEmployeeName());
        map.put("employeeNumber", c.getEmployeeNumber());
        map.put("email", c.getEmail());
        map.put("positionTitle", c.getPositionTitle());
        map.put("departmentName", c.getDepartmentName());
        map.put("vacancyId", c.getVacancyId());
        map.put("vacancyTitle", c.getVacancyTitle());
        map.put("vacancySource", c.getVacancySource());
        map.put("joiningDate", c.getJoiningDate());
        map.put("startDate", c.getStartDate());
        map.put("completedDate", c.getCompletedDate());
        map.put("status", c.getStatus());
        map.put("progress", c.getProgress() == null ? 0 : c.getProgress());
        map.put("notes", c.getNotes());
        map.put("tasksTotal", tasks.size());
        map.put("tasksCompleted", completed);
        if (includeTasks) {
            map.put("tasks", tasks.stream().sorted(Comparator
                    .comparing(HrOnboardingTask::getSortOrder, Comparator.nullsLast(Integer::compareTo))
                    .thenComparing(HrOnboardingTask::getId)).map(t -> {
                Map<String, Object> tm = new LinkedHashMap<>();
                tm.put("id", t.getId());
                tm.put("title", t.getTitle());
                tm.put("category", t.getCategory());
                tm.put("description", t.getDescription());
                tm.put("dueDate", t.getDueDate());
                tm.put("status", t.getStatus());
                tm.put("assignedTo", t.getAssignedTo());
                tm.put("completedDate", t.getCompletedDate());
                tm.put("sortOrder", t.getSortOrder());
                return tm;
            }).toList());
        }
        return map;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> summary(List<Map<String, Object>> cases) {
        long total = cases.size();
        long completed = cases.stream().filter(c -> "COMPLETED".equalsIgnoreCase(String.valueOf(c.get("status")))).count();
        long inProgress = cases.stream().filter(c -> "IN_PROGRESS".equalsIgnoreCase(String.valueOf(c.get("status")))).count();
        long notStarted = cases.stream().filter(c -> "NOT_STARTED".equalsIgnoreCase(String.valueOf(c.get("status")))).count();
        long totalTasks = cases.stream().mapToLong(c -> ((Number) c.getOrDefault("tasksTotal", 0)).longValue()).sum();
        long completedTasks = cases.stream().mapToLong(c -> ((Number) c.getOrDefault("tasksCompleted", 0)).longValue()).sum();
        Map<String, Object> s = new LinkedHashMap<>();
        s.put("totalCases", total);
        s.put("completedCases", completed);
        s.put("inProgressCases", inProgress);
        s.put("notStartedCases", notStarted);
        s.put("totalTasks", totalTasks);
        s.put("completedTasks", completedTasks);
        s.put("overallProgress", totalTasks == 0 ? 0 : Math.round((completedTasks * 100.0) / totalTasks));
        return s;
    }
}
