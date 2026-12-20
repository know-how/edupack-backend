package com.edupack.hrprofile.api;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Hr.context.Repositories.HumanResourceEmployeeRepository;
import com.edupack.Payroll.context.Models.HumanResourcePayrollDeduction;
import com.edupack.Payroll.context.Models.HumanResourcePayrollContribution;
import com.edupack.Payroll.context.Models.HumanResourcePayrollPayRate;
import com.edupack.Payroll.context.Models.HumanResourcePayrollPayslip;
import com.edupack.Payroll.context.Repositories.HumanResourcePayrollPayRateRepository;
import com.edupack.Payroll.context.Repositories.HumanResourcePayrollPayslipRepository;
import com.edupack.Recruitment.context.Models.RecruitmentApplicantDetail;
import com.edupack.Recruitment.context.Models.RecruitmentJobVacant;
import com.edupack.Recruitment.context.Repositories.RecruitmentApplicantDetailRepository;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.curriculummanagement.Models.CurriculumClass;
import com.edupack.curriculummanagement.Models.CurriculumCourse;
import com.edupack.curriculummanagement.Repositories.CurriculumClassRepository;
import com.edupack.curriculummanagement.Repositories.CurriculumCourseRepository;
import com.edupack.security.management.models.PasswordHistory;
import com.edupack.security.management.models.SecurityAuditLog;
import com.edupack.security.management.models.SecuritySession;
import com.edupack.security.management.models.UserSecurityProfile;
import com.edupack.security.management.repositories.PasswordHistoryRepository;
import com.edupack.security.management.repositories.SecurityAuditLogRepository;
import com.edupack.security.management.repositories.SecuritySessionRepository;
import com.edupack.security.management.repositories.UserSecurityProfileRepository;
import com.edupack.usermanager.accesscontrol.accessRoutes.service.ModulePermissionSyncService;
import com.edupack.usermanager.group.Models.UserGroup;
import com.edupack.usermanager.user.model.User;
import com.edupack.usermanager.user.model.enums.UserSourceType;
import com.edupack.usermanager.user.repository.UserRepository;
import com.edupack.workspace.models.LecturerCourseAssignment;
import com.edupack.workspace.models.LecturerProfile;
import com.edupack.workspace.repositories.LecturerAssignmentRepository;
import com.edupack.workspace.repositories.LecturerProfileRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@Tag(name = "Human Resource Employee Profile")
@RequestMapping("/v1/hr")
@RequiredArgsConstructor
public class EmployeeProfileController {

    private final HumanResourceEmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final RecruitmentApplicantDetailRepository applicantRepository;
    private final HumanResourcePayrollPayRateRepository payRateRepository;
    private final HumanResourcePayrollPayslipRepository payslipRepository;
    private final LecturerProfileRepository lecturerProfileRepository;
    private final LecturerAssignmentRepository lecturerAssignmentRepository;
    private final CurriculumCourseRepository curriculumCourseRepository;
    private final CurriculumClassRepository curriculumClassRepository;
    private final UserSecurityProfileRepository securityProfileRepository;
    private final SecuritySessionRepository securitySessionRepository;
    private final SecurityAuditLogRepository securityAuditRepository;
    private final PasswordHistoryRepository passwordHistoryRepository;

    @GetMapping("/employee-profile/{employeeId}")
    @Transactional(readOnly = true)
    @Operation(summary = "Get an employee profile together with linked account, recruitment, payroll, lecturer and security data")
    public Map<String, Object> getEmployeeProfile(@PathVariable Long employeeId, Authentication authentication) {
        HumanResourceEmployee employee = employeeRepository.findById(employeeId)
                .filter(e -> !e.isDeleted())
                .orElseThrow(() -> new RecordNotFoundException("Employee not found: " + employeeId));

        User account = userRepository.findAll().stream()
                .filter(u -> u.getSourceType() == UserSourceType.EMPLOYEE
                        && Objects.equals(u.getSourceId(), employee.getId()))
                .findFirst()
                .orElseGet(() -> userRepository.findAll().stream()
                        .filter(u -> (employee.getEmail() != null && employee.getEmail().equalsIgnoreCase(u.getEmail()))
                                || (employee.getEmail() != null && employee.getEmail().equalsIgnoreCase(u.getUsername())))
                        .findFirst().orElse(null));

        boolean admin = ModulePermissionSyncService.isAdmin(authentication);
        Set<String> authorities = grantedAuthorities(authentication);
        boolean payrollAccess = admin || hasAuthorityPath(authorities, "/v1/hr/payroll") || hasGroup(authentication, "PAYROLL");
        boolean recruitmentAccess = admin || hasAuthorityPath(authorities, "/v1/hr/recruitment")
                || hasAuthorityPath(authorities, "/v1/hr/job-vacancies");
        boolean lecturerAccess = admin || hasAuthorityPath(authorities, "/v1/lecturer-portal")
                || hasAuthorityPath(authorities, "/api/v1/curriculum") || hasGroup(authentication, "ACADEMIC_STAFF");
        boolean securityAccess = admin
                || hasAuthorityPath(authorities, "/v1/security/users")
                || hasAuthorityPath(authorities, "/v1/security/sessions")
                || hasAuthorityPath(authorities, "/v1/security/audit-logs")
                || hasAuthorityPath(authorities, "/v1/security/audit");

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("employee", buildEmployeeMap(employee));
        result.put("account", account == null ? null : buildAccountMap(account));
        result.put("access", Map.of(
                "payroll", payrollAccess,
                "recruitment", recruitmentAccess,
                "lecturer", lecturerAccess,
                "security", securityAccess));

        if (recruitmentAccess) {
            result.put("recruitment", buildRecruitment(employee));
        }
        if (payrollAccess) {
            result.put("payroll", buildPayroll(employee));
        }
        if (lecturerAccess) {
            result.put("lecturer", buildLecturer(employee));
        }
        if (securityAccess && account != null) {
            result.put("security", buildSecurity(account));
        }
        return result;
    }

    private Map<String, Object> buildEmployeeMap(HumanResourceEmployee employee) {
        Map<String, Object> employeeMap = new LinkedHashMap<>();
        employeeMap.put("id", employee.getId());
        employeeMap.put("firstname", employee.getFirstname());
        employeeMap.put("middlename", employee.getMiddlename());
        employeeMap.put("lastname", employee.getLastname());
        employeeMap.put("fullname", ((employee.getFirstname() == null ? "" : employee.getFirstname()) + " "
                + (employee.getLastname() == null ? "" : employee.getLastname())).trim());
        employeeMap.put("title", employee.getTitle() == null ? null : employee.getTitle().name());
        employeeMap.put("email", employee.getEmail());
        employeeMap.put("ecnumber", employee.getEcnumber());
        employeeMap.put("nationalId", employee.getNationalId());
        employeeMap.put("gender", employee.getGender() == null ? null : employee.getGender().name());
        employeeMap.put("dateOfBirth", employee.getDateOfBirth());
        employeeMap.put("joiningDate", employee.getJoiningDate());
        employeeMap.put("nationality", employee.getNationality());
        employeeMap.put("maritalStatus", employee.getMaritalStatus() == null ? null : employee.getMaritalStatus().name());
        employeeMap.put("phoneNumber", employee.getPhoneNumber());
        employeeMap.put("address", employee.getAddress());
        employeeMap.put("religion", employee.getReligion());
        employeeMap.put("driverLicenseNumber", employee.getDriverLicenseNumber());
        employeeMap.put("employmentStatus", employee.getEmploymentStatus() == null ? null : employee.getEmploymentStatus().name());
        employeeMap.put("type", employee.getType() == null ? null : employee.getType().name());
        employeeMap.put("active", employee.isActive());
        employeeMap.put("enabled", employee.getEnabled());
        employeeMap.put("department", employee.getDepartment() == null ? null : employee.getDepartment().getName());
        employeeMap.put("departmentId", employee.getDepartment() == null ? null : employee.getDepartment().getId());
        employeeMap.put("subDepartment", employee.getSubDepartment() == null ? null : employee.getSubDepartment().getName());
        employeeMap.put("section", employee.getSection() == null ? null : employee.getSection().getName());
        employeeMap.put("position", employee.getPosition() == null ? null : employee.getPosition().getTitle());
        employeeMap.put("positionId", employee.getPosition() == null ? null : employee.getPosition().getId());
        employeeMap.put("grade", employee.getPosition() != null && employee.getPosition().getGrade() != null
                ? employee.getPosition().getGrade().getGrade() : null);
        employeeMap.put("gradeId", employee.getPosition() != null && employee.getPosition().getGrade() != null
                ? employee.getPosition().getGrade().getId() : null);
        return employeeMap;
    }

    private Map<String, Object> buildAccountMap(User account) {
        Map<String, Object> accountMap = new LinkedHashMap<>();
        accountMap.put("userId", account.getId());
        accountMap.put("username", account.getUsername());
        accountMap.put("email", account.getEmail());
        accountMap.put("enabled", account.isEnabled());
        accountMap.put("sourceType", account.getSourceType() == null ? null : account.getSourceType().name());
        accountMap.put("sourceId", account.getSourceId());
        List<Map<String, Object>> groups = new ArrayList<>();
        if (account.getUserGroups() != null) {
            for (UserGroup group : account.getUserGroups()) {
                Map<String, Object> g = new LinkedHashMap<>();
                g.put("id", group.getId());
                g.put("name", group.getName());
                groups.add(g);
            }
        }
        accountMap.put("userGroups", groups);
        return accountMap;
    }

    private Map<String, Object> buildRecruitment(HumanResourceEmployee employee) {
        RecruitmentApplicantDetail applicant = employee.getApplicant();
        if (applicant == null && employee.getEmail() != null) {
            applicant = applicantRepository.findAll().stream()
                    .filter(a -> employee.getEmail().equalsIgnoreCase(a.getEmail()))
                    .findFirst().orElse(null);
        }
        Map<String, Object> section = new LinkedHashMap<>();
        section.put("linked", applicant != null);
        if (applicant == null) {
            section.put("vacancies", List.of());
            return section;
        }
        section.put("applicantId", applicant.getId());
        section.put("applicantName", ((applicant.getFirstname() == null ? "" : applicant.getFirstname()) + " "
                + (applicant.getLastname() == null ? "" : applicant.getLastname())).trim());
        section.put("applicantEmail", applicant.getEmail());
        section.put("appliedDate", applicant.getCreatedDate());
        section.put("employmentStatus", applicant.getEmploymentStatus() == null ? null : applicant.getEmploymentStatus().name());
        section.put("interviewStatus", applicant.getInterviewStatus());
        section.put("aiScore", applicant.getAiScore());
        List<Map<String, Object>> vacancies = new ArrayList<>();
        if (applicant.getVacancies() != null) {
            for (RecruitmentJobVacant vacancy : applicant.getVacancies()) {
                Map<String, Object> v = new LinkedHashMap<>();
                v.put("id", vacancy.getId());
                v.put("title", vacancy.getDesignation() == null ? "Vacancy" : vacancy.getDesignation().getTitle());
                v.put("category", vacancy.getCategory() == null ? null : vacancy.getCategory().getCategory());
                v.put("department", vacancy.getSubDepartment() == null ? null : vacancy.getSubDepartment().getName());
                v.put("section", vacancy.getSection() == null ? null : vacancy.getSection().getName());
                v.put("internal", Boolean.TRUE.equals(vacancy.getDepartmentRequest()));
                v.put("source", Boolean.TRUE.equals(vacancy.getDepartmentRequest())
                        ? "Internal / Department Request" : "External Advertisement");
                v.put("jobType", vacancy.getJobType() == null ? null : vacancy.getJobType().name());
                v.put("openingDate", vacancy.getOpeningDate());
                v.put("closingDate", vacancy.getClosingDate());
                v.put("required", vacancy.getRequired());
                v.put("description", vacancy.getDescription());
                vacancies.add(v);
            }
        }
        section.put("vacancies", vacancies);
        return section;
    }

    private Map<String, Object> buildPayroll(HumanResourceEmployee employee) {
        Map<String, Object> payroll = new LinkedHashMap<>();
        if (employee.getPosition() != null && employee.getPosition().getPayGrade() != null) {
            var payGrade = employee.getPosition().getPayGrade();
            Map<String, Object> gradeMap = new LinkedHashMap<>();
            gradeMap.put("id", payGrade.getId());
            gradeMap.put("name", payGrade.getPayGradeName() == null ? null : payGrade.getPayGradeName().getGrade());
            gradeMap.put("minimumSalary", payGrade.getMinimumSalary());
            gradeMap.put("maximumSalary", payGrade.getMaximumSalary());
            payroll.put("payGrade", gradeMap);
        } else {
            payroll.put("payGrade", null);
        }
        List<Map<String, Object>> payRates = new ArrayList<>();
        for (HumanResourcePayrollPayRate rate : payRateRepository.findAll()) {
            if (rate.getEmployee() != null && rate.getEmployee().stream()
                    .anyMatch(e -> Objects.equals(e.getId(), employee.getId()))) {
                Map<String, Object> r = new LinkedHashMap<>();
                r.put("id", rate.getId());
                r.put("payRate", rate.getPayRate());
                r.put("payType", rate.getPayType() == null ? null : rate.getPayType().name());
                r.put("effectiveDate", rate.getEffectiveDate());
                r.put("active", rate.getIsActive());
                payRates.add(r);
            }
        }
        payRates.sort(Comparator.comparing(r -> String.valueOf(r.get("effectiveDate")), Comparator.reverseOrder()));
        payroll.put("payRates", payRates);

        List<HumanResourcePayrollPayslip> payslips = payslipRepository.findAll().stream()
                .filter(p -> p.getEmployee() != null && Objects.equals(p.getEmployee().getId(), employee.getId()))
                .sorted(Comparator.comparing((HumanResourcePayrollPayslip p) ->
                        p.getPayroll() == null || p.getPayroll().getPayrollDate() == null
                                ? java.time.LocalDate.MIN : p.getPayroll().getPayrollDate()).reversed())
                .limit(8).toList();
        List<Map<String, Object>> slipViews = new ArrayList<>();
        for (HumanResourcePayrollPayslip slip : payslips) {
            Map<String, Object> s = new LinkedHashMap<>();
            s.put("id", slip.getId());
            s.put("payrollDate", slip.getPayroll() == null ? null : slip.getPayroll().getPayrollDate());
            s.put("status", slip.getPayroll() == null || slip.getPayroll().getStatus() == null
                    ? null : slip.getPayroll().getStatus().name());
            s.put("grossEarnings", slip.getGrossEarnings());
            s.put("preTaxDeductions", slip.getPreTaxDeductions());
            s.put("taxAmount", slip.getTaxAmount());
            s.put("postTaxDeductions", slip.getPostTaxDeductions());
            s.put("totalContributions", slip.getTotalContributions());
            s.put("netPay", slip.getNetPay());
            slipViews.add(s);
        }
        payroll.put("payslips", slipViews);

        List<Map<String, Object>> contributions = new ArrayList<>();
        if (employee.getContributions() != null) {
            for (HumanResourcePayrollContribution contribution : employee.getContributions()) {
                Map<String, Object> c = new LinkedHashMap<>();
                c.put("id", contribution.getId());
                c.put("name", contribution.getPayComponent() == null ? "Contribution" : contribution.getPayComponent().getName());
                c.put("employeeAmount", contribution.getEmployeeAmount());
                c.put("companyAmount", contribution.getCompanyAmount());
                c.put("startDate", contribution.getStartDate());
                contributions.add(c);
            }
        }
        payroll.put("contributions", contributions);
        List<Map<String, Object>> deductions = new ArrayList<>();
        if (employee.getDeductions() != null) {
            for (HumanResourcePayrollDeduction deduction : employee.getDeductions()) {
                Map<String, Object> d = new LinkedHashMap<>();
                d.put("id", deduction.getId());
                d.put("name", deduction.getPayComponent() == null ? "Deduction" : deduction.getPayComponent().getName());
                d.put("amount", deduction.getAmount());
                d.put("startDate", deduction.getStartDate());
                deductions.add(d);
            }
        }
        payroll.put("deductions", deductions);
        return payroll;
    }

    private Map<String, Object> buildLecturer(HumanResourceEmployee employee) {
        Map<String, Object> section = new LinkedHashMap<>();
        List<LecturerProfile> profiles = lecturerProfileRepository.findAll().stream()
                .filter(p -> Objects.equals(p.getEmployeeId(), employee.getId())).toList();
        section.put("isLecturer", !profiles.isEmpty());
        section.put("profiles", profiles.stream().map(p -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", p.getId());
            map.put("staffNumber", p.getStaffNumber());
            map.put("qualification", p.getQualification());
            map.put("specialization", p.getSpecialization());
            map.put("office", p.getOffice());
            map.put("phone", p.getPhone());
            map.put("maxWeeklyHours", p.getMaxWeeklyHours());
            map.put("status", p.getStatus());
            return map;
        }).toList());
        List<Map<String, Object>> assignments = new ArrayList<>();
        for (LecturerProfile profile : profiles) {
            for (LecturerCourseAssignment assignment : lecturerAssignmentRepository
                    .findByLecturerIdAndDeletedFalseOrderByIdDesc(profile.getId())) {
                Map<String, Object> a = new LinkedHashMap<>();
                a.put("id", assignment.getId());
                a.put("courseId", assignment.getCourseId());
                CurriculumCourse course = assignment.getCourseId() == null ? null
                        : curriculumCourseRepository.findById(assignment.getCourseId()).orElse(null);
                a.put("courseCode", course == null ? null : course.getCode());
                a.put("courseTitle", course == null ? null : course.getTitle());
                a.put("role", assignment.getRole());
                a.put("weeklyHours", assignment.getWeeklyHours());
                a.put("status", assignment.getStatus());
                a.put("academicYearId", assignment.getAcademicYearId());
                a.put("semesterId", assignment.getSemesterId());
                assignments.add(a);
            }
        }
        section.put("assignments", assignments);
        List<Map<String, Object>> classes = new ArrayList<>();
        for (CurriculumClass clazz : curriculumClassRepository.findAll()) {
            if (clazz.getInstructorId() != null && Objects.equals(clazz.getInstructorId(), employee.getId())) {
                Map<String, Object> c = new LinkedHashMap<>();
                c.put("id", clazz.getId());
                c.put("name", clazz.getName());
                c.put("courseCode", clazz.getCourse() == null ? null : clazz.getCourse().getCode());
                c.put("courseTitle", clazz.getCourse() == null ? null : clazz.getCourse().getTitle());
                c.put("capacity", clazz.getCapacity());
                classes.add(c);
            }
        }
        section.put("classes", classes);
        return section;
    }

    private Map<String, Object> buildSecurity(User account) {
        Map<String, Object> security = new LinkedHashMap<>();
        UserSecurityProfile profile = securityProfileRepository.findByUser_Id(account.getId()).orElse(null);
        if (profile != null) {
            Map<String, Object> status = new LinkedHashMap<>();
            status.put("twoFactorEnabled", profile.isTwoFactorEnabled());
            status.put("failedLoginAttempts", profile.getFailedLoginAttempts());
            status.put("lockedUntil", profile.getLockedUntil());
            status.put("mustChangePassword", profile.isMustChangePassword());
            status.put("passwordChangedAt", profile.getPasswordChangedAt());
            status.put("lastLoginAt", profile.getLastLoginAt());
            status.put("lastLoginIp", profile.getLastLoginIp());
            security.put("status", status);
        } else {
            security.put("status", null);
        }
        List<SecuritySession> sessions = securitySessionRepository
                .findByUser_IdAndRevokedFalseAndExpiresAtAfterOrderByLastSeenAtDesc(account.getId(), LocalDateTime.now());
        security.put("activeSessions", sessions.stream().map(s -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", s.getId());
            map.put("sessionId", s.getSessionId());
            map.put("ipAddress", s.getIpAddress());
            map.put("userAgent", s.getUserAgent());
            map.put("lastSeenAt", s.getLastSeenAt());
            map.put("expiresAt", s.getExpiresAt());
            return map;
        }).toList());

        List<SecurityAuditLog> logs = securityAuditRepository.findAll().stream()
                .filter(l -> (l.getUsername() != null && l.getUsername().equalsIgnoreCase(account.getUsername()))
                        || (l.getUser() != null && Objects.equals(l.getUser().getId(), account.getId())))
                .sorted(Comparator.comparing(SecurityAuditLog::getOccurredAt,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(20).toList();
        security.put("auditLogs", logs.stream().map(l -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", l.getId());
            map.put("eventType", l.getEventType());
            map.put("severity", l.getSeverity());
            map.put("ipAddress", l.getIpAddress());
            map.put("details", l.getDetails());
            map.put("occurredAt", l.getOccurredAt());
            return map;
        }).toList());

        long passwordChangeCount = passwordHistoryRepository.countByUser_Id(account.getId());
        List<PasswordHistory> history = passwordHistoryRepository
                .findByUser_IdOrderByCreatedDateDesc(account.getId(), PageRequest.of(0, 10));
        Map<String, Object> password = new LinkedHashMap<>();
        password.put("changeCount", passwordChangeCount);
        password.put("historyDates", history.stream().map(PasswordHistory::getCreatedDate).toList());
        security.put("password", password);

        long loginEvents30d = securityAuditRepository.findAll().stream()
                .filter(l -> l.getUsername() != null && l.getUsername().equalsIgnoreCase(account.getUsername()))
                .filter(l -> l.getOccurredAt() != null && l.getOccurredAt().isAfter(LocalDateTime.now().minusDays(30)))
                .filter(l -> l.getEventType() != null && l.getEventType().toUpperCase().contains("LOGIN"))
                .count();
        security.put("loginEventsLast30Days", loginEvents30d);
        return security;
    }

    private Set<String> grantedAuthorities(Authentication authentication) {
        if (authentication == null) {
            return Set.of();
        }
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());
    }

    private boolean hasAuthorityPath(Set<String> authorities, String pathFragment) {
        return authorities.stream().anyMatch(a -> a != null && a.contains(":" + pathFragment));
    }

    private boolean hasGroup(Authentication authentication, String groupName) {
        if (authentication == null || !(authentication.getPrincipal() instanceof User user)
                || user.getUserGroups() == null) {
            return false;
        }
        return user.getUserGroups().stream().anyMatch(g -> groupName.equalsIgnoreCase(g.getName()));
    }
}
