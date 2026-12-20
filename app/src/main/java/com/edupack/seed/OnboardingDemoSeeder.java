package com.edupack.seed;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Hr.context.Repositories.HumanResourceEmployeeRepository;
import com.edupack.Recruitment.context.Models.RecruitmentApplicantDetail;
import com.edupack.Recruitment.context.Models.RecruitmentJobVacant;
import com.edupack.onboarding.model.HrOnboardingCase;
import com.edupack.onboarding.model.HrOnboardingTask;
import com.edupack.onboarding.repository.HrOnboardingCaseRepository;
import com.edupack.onboarding.repository.HrOnboardingTaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class OnboardingDemoSeeder {

    private final HumanResourceEmployeeRepository employeeRepository;
    private final HrOnboardingCaseRepository caseRepository;
    private final HrOnboardingTaskRepository taskRepository;

    private record TaskSpec(String title, String category, String description, int dueOffset, String assignedTo) {
    }

    private static final List<TaskSpec> TASK_SPECS = List.of(
            new TaskSpec("Signed employment contract", "Documentation", "Employment contract signed and filed", 0, "Human Resources"),
            new TaskSpec("Verify national ID and certificates", "Documentation", "Verify identity and academic certificates", 1, "Human Resources"),
            new TaskSpec("Capture payroll and bank details", "Payroll", "Capture bank account, tax and NSSA details", 1, "Payroll Office"),
            new TaskSpec("Create IT account and email", "IT", "Create user account, email and grant module permissions", 0, "ICT Services"),
            new TaskSpec("Issue staff ID card", "Facilities", "Capture photo and issue access card", 2, "Registry"),
            new TaskSpec("Department induction and workstation", "Facilities", "Assign workstation and conduct departmental induction", 3, "Department Head"),
            new TaskSpec("Health and safety induction", "Compliance", "Complete workplace health and safety briefing", 5, "Safety Officer"),
            new TaskSpec("Confirm probation objectives", "Performance", "Agree probation objectives with supervisor", 7, "Line Manager")
    );

    public void seed() {
        LocalDate cutoff = LocalDate.now().minusDays(45);
        List<HumanResourceEmployee> employees = employeeRepository.findAll().stream()
                .filter(e -> !e.isDeleted())
                .filter(e -> e.getJoiningDate() != null && !e.getJoiningDate().isBefore(cutoff))
                .filter(e -> e.getEcnumber() != null && !"admin".equalsIgnoreCase(e.getEcnumber()))
                .sorted((a, b) -> Long.compare(a.getId(), b.getId()))
                .toList();
        int created = 0;
        int index = 0;
        for (HumanResourceEmployee employee : employees) {
            if (caseRepository.existsByEmployeeId(employee.getId())) {
                index++;
                continue;
            }
            RecruitmentApplicantDetail applicant = employee.getApplicant();
            RecruitmentJobVacant vacancy = null;
            if (applicant != null && applicant.getVacancies() != null && !applicant.getVacancies().isEmpty()) {
                vacancy = applicant.getVacancies().get(0);
            }
            HrOnboardingCase onboarding = new HrOnboardingCase();
            onboarding.setEmployeeId(employee.getId());
            onboarding.setEmployeeName(((employee.getFirstname() == null ? "" : employee.getFirstname()) + " "
                    + (employee.getLastname() == null ? "" : employee.getLastname())).trim());
            onboarding.setEmployeeNumber(employee.getEcnumber());
            onboarding.setEmail(employee.getEmail());
            onboarding.setPositionTitle(employee.getPosition() == null ? null : employee.getPosition().getTitle());
            onboarding.setDepartmentName(employee.getDepartment() == null ? null : employee.getDepartment().getName());
            onboarding.setJoiningDate(employee.getJoiningDate());
            onboarding.setStartDate(employee.getJoiningDate() != null ? employee.getJoiningDate() : LocalDate.now());
            if (vacancy != null) {
                onboarding.setVacancyId(vacancy.getId());
                onboarding.setVacancyTitle(vacancy.getDesignation() == null ? "Vacancy" : vacancy.getDesignation().getTitle());
                onboarding.setVacancySource(Boolean.TRUE.equals(vacancy.getDepartmentRequest()) ? "Internal" : "External");
            }
            boolean completedCase = index >= 4;
            onboarding.setNotes(completedCase
                    ? "Onboarding completed successfully"
                    : "Onboarding in progress - follow up with responsible officers");
            onboarding.setStatus(completedCase ? "COMPLETED" : "IN_PROGRESS");
            onboarding = caseRepository.save(onboarding);

            int doneCount = completedCase ? TASK_SPECS.size() : Math.max(2, 5 - (index % 3));
            int completedTasks = 0;
            for (int i = 0; i < TASK_SPECS.size(); i++) {
                TaskSpec spec = TASK_SPECS.get(i);
                HrOnboardingTask task = new HrOnboardingTask();
                task.setCaseId(onboarding.getId());
                task.setTitle(spec.title());
                task.setCategory(spec.category());
                task.setDescription(spec.description());
                task.setDueDate(onboarding.getStartDate().plusDays(spec.dueOffset()));
                task.setAssignedTo(spec.assignedTo());
                task.setSortOrder(i + 1);
                if (i < doneCount) {
                    task.setStatus("COMPLETED");
                    task.setCompletedDate(onboarding.getStartDate().plusDays(Math.min(spec.dueOffset(), 1)));
                    completedTasks++;
                } else if (i == doneCount && !completedCase) {
                    task.setStatus("IN_PROGRESS");
                } else {
                    task.setStatus("PENDING");
                }
                taskRepository.save(task);
            }
            int progress = (int) Math.round((completedTasks * 100.0) / TASK_SPECS.size());
            onboarding.setProgress(progress);
            if (completedCase) {
                onboarding.setCompletedDate(onboarding.getStartDate().plusDays(7));
            }
            caseRepository.save(onboarding);
            created++;
            index++;
        }
        log.info("[demo-seed] Onboarding: {} case(s) seeded with {} checklist task template(s)", created, TASK_SPECS.size());
    }
}
