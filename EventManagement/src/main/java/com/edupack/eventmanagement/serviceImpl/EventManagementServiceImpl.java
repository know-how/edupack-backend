package com.edupack.eventmanagement.serviceImpl;

import com.edupack.admission.Models.AdmissionAcademicYear;
import com.edupack.admission.Models.AdmissionSession;
import com.edupack.admission.Repositories.AdmissionAcademicYearRepository;
import com.edupack.admission.Repositories.AdmissionSessionRepository;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.tenancy.TenantContext;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.eventmanagement.model.EventManagementEvent;
import com.edupack.eventmanagement.model.EventManagementRegistration;
import com.edupack.eventmanagement.repository.EventManagementEventRepository;
import com.edupack.eventmanagement.repository.EventManagementRegistrationRepository;
import com.edupack.eventmanagement.service.EventManagementService;
import com.edupack.exammanagement.Models.ExamManagementExam;
import com.edupack.exammanagement.Repositories.ExamManagementExamRepository;
import com.edupack.Leave.context.Models.HumanResourceLeaveApplication;
import com.edupack.Leave.context.Repositories.HumanResourceLeaveApplicationRepository;
import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Payroll.context.Models.HumanResourcePayrollPayPeriod;
import com.edupack.Payroll.context.Repositories.HumanResourcePayrollPayPeriodRepository;
import com.edupack.usermanager.accesscontrol.accessRoutes.service.ModulePermissionSyncService;
import com.edupack.usermanager.user.model.User;
import com.edupack.usermanager.user.model.enums.UserSourceType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class EventManagementServiceImpl implements EventManagementService {

    private static final List<String> TYPES = List.of("MEETING", "CONFERENCE", "WORKSHOP", "ACADEMIC", "SPORTS", "CULTURAL", "CEREMONY", "OTHER");
    private static final List<String> STATUSES = List.of("PLANNED", "CONFIRMED", "ONGOING", "COMPLETED", "CANCELLED");
    private static final List<String> REG_STATUSES = List.of("REGISTERED", "ATTENDED", "CANCELLED");
    private static final List<String> CATEGORIES = List.of("Academic", "Administration", "Student Affairs", "Research", "Community", "Sports & Culture", "Governance", "Other");

    private final EventManagementEventRepository eventRepository;
    private final EventManagementRegistrationRepository registrationRepository;
    private final HumanResourceLeaveApplicationRepository leaveApplicationRepository;
    private final AdmissionAcademicYearRepository academicYearRepository;
    private final AdmissionSessionRepository admissionSessionRepository;
    private final HumanResourcePayrollPayPeriodRepository payPeriodRepository;
    private final ExamManagementExamRepository examRepository;
    private final JdbcTemplate jdbcTemplate;

    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> all() {
        return eventRepository.findByDeletedFalseOrderByStartDateTimeAsc().stream().map(this::eventMap).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> upcoming(int limit) {
        LocalDateTime now = LocalDateTime.now();
        return eventRepository.findByDeletedFalseOrderByStartDateTimeAsc().stream()
                .filter(e -> e.getStartDateTime() != null && (e.getEndDateTime() != null
                        ? e.getEndDateTime().isAfter(now) : e.getStartDateTime().isAfter(now)))
                .filter(e -> !"CANCELLED".equalsIgnoreCase(e.getStatus()))
                .limit(Math.max(1, Math.min(limit, 100)))
                .map(this::eventMap).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> list(String status, String type, String search) {
        String q = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);
        return eventRepository.findByDeletedFalseOrderByStartDateTimeAsc().stream()
                .filter(e -> status == null || status.isBlank() || "ALL".equalsIgnoreCase(status) || status.equalsIgnoreCase(e.getStatus()))
                .filter(e -> type == null || type.isBlank() || "ALL".equalsIgnoreCase(type) || type.equalsIgnoreCase(e.getEventType()))
                .filter(e -> q.isEmpty() || ((e.getTitle() == null ? "" : e.getTitle()) + " "
                        + (e.getDescription() == null ? "" : e.getDescription()) + " "
                        + (e.getVenue() == null ? "" : e.getVenue()) + " "
                        + (e.getOrganizer() == null ? "" : e.getOrganizer()) + " "
                        + (e.getCategory() == null ? "" : e.getCategory())).toLowerCase(Locale.ROOT).contains(q))
                .map(this::eventMap).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> get(Long id) {
        EventManagementEvent event = requireEvent(id);
        Map<String, Object> map = eventMap(event);
        map.put("registrations", registrationRepository.findByEventIdAndDeletedFalseOrderByIdDesc(id).stream()
                .map(this::registrationMap).toList());
        return map;
    }

    @Override
    @Transactional
    public Map<String, Object> create(Map<String, Object> body) {
        EventManagementEvent event = new EventManagementEvent();
        apply(event, body);
        event.setDeleted(false);
        event.setActive(true);
        return eventMap(eventRepository.save(event));
    }

    @Override
    @Transactional
    public Map<String, Object> update(Long id, Map<String, Object> body) {
        EventManagementEvent event = requireEvent(id);
        apply(event, body);
        return eventMap(eventRepository.save(event));
    }

    @Override
    @Transactional
    public Map<String, Object> updateStatus(Long id, Map<String, Object> body) {
        EventManagementEvent event = requireEvent(id);
        event.setStatus(normalizeStatus(body == null ? null : str(body.get("status")), STATUSES, "PLANNED"));
        return eventMap(eventRepository.save(event));
    }

    @Override
    @Transactional
    public Map<String, Object> delete(Long id) {
        EventManagementEvent event = requireEvent(id);
        event.setDeleted(true);
        event.setActive(false);
        eventRepository.save(event);
        return Map.of("message", "Event deleted");
    }

    @Override
    public Map<String, Object> categories() {
        return Map.of("types", TYPES, "categories", CATEGORIES, "statuses", STATUSES);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> registrations(Long eventId, String status, String search) {
        String q = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);
        List<EventManagementRegistration> rows = eventId == null
                ? registrationRepository.findByDeletedFalseOrderByIdDesc()
                : registrationRepository.findByEventIdAndDeletedFalseOrderByIdDesc(eventId);
        Map<Long, EventManagementEvent> eventCache = eventRepository.findAll().stream()
                .collect(Collectors.toMap(EventManagementEvent::getId, e -> e, (a, b) -> a));
        return rows.stream()
                .filter(r -> status == null || status.isBlank() || "ALL".equalsIgnoreCase(status) || status.equalsIgnoreCase(r.getStatus()))
                .filter(r -> q.isEmpty() || ((r.getAttendeeName() == null ? "" : r.getAttendeeName()) + " "
                        + (r.getEmail() == null ? "" : r.getEmail()) + " "
                        + (r.getOrganization() == null ? "" : r.getOrganization())).toLowerCase(Locale.ROOT).contains(q))
                .map(r -> registrationMap(r, eventCache.get(r.getEventId())))
                .toList();
    }

    @Override
    @Transactional
    public Map<String, Object> createRegistration(Map<String, Object> body) {
        Long eventId = toLong(body == null ? null : body.get("eventId"));
        if (eventId == null) {
            throw new InvalidRequestException("eventId is required");
        }
        EventManagementEvent event = requireEvent(eventId);
        String attendeeName = str(body.get("attendeeName"));
        if (attendeeName == null) {
            throw new InvalidRequestException("Attendee name is required");
        }
        long current = activeRegistrations(eventId);
        if (event.getCapacity() != null && event.getCapacity() > 0 && current >= event.getCapacity()) {
            throw new InvalidRequestException("Event capacity has been reached");
        }
        EventManagementRegistration registration = new EventManagementRegistration();
        registration.setEventId(eventId);
        registration.setAttendeeName(attendeeName);
        registration.setEmail(str(body.get("email")));
        registration.setPhone(str(body.get("phone")));
        registration.setOrganization(str(body.get("organization")));
        registration.setStatus("REGISTERED");
        registration.setRegistrationDate(LocalDateTime.now());
        registration.setNotes(str(body.get("notes")));
        registration = registrationRepository.save(registration);
        event.setRegisteredCount((int) activeRegistrations(eventId));
        eventRepository.save(event);
        return registrationMap(registration, event);
    }

    @Override
    @Transactional
    public Map<String, Object> updateRegistrationStatus(Long id, Map<String, Object> body) {
        EventManagementRegistration registration = registrationRepository.findById(id)
                .filter(r -> !r.isDeleted())
                .orElseThrow(() -> new RecordNotFoundException("Registration not found: " + id));
        String status = normalizeStatus(body == null ? null : str(body.get("status")), REG_STATUSES, "REGISTERED");
        registration.setStatus(status);
        registration.setAttendedAt("ATTENDED".equals(status) ? LocalDateTime.now() : null);
        registration = registrationRepository.save(registration);
        EventManagementEvent event = eventRepository.findById(registration.getEventId()).orElse(null);
        if (event != null) {
            event.setRegisteredCount((int) activeRegistrations(event.getId()));
            eventRepository.save(event);
        }
        return registrationMap(registration, event);
    }

    @Override
    @Transactional
    public Map<String, Object> deleteRegistration(Long id) {
        EventManagementRegistration registration = registrationRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Registration not found: " + id));
        registration.setDeleted(true);
        registrationRepository.save(registration);
        EventManagementEvent event = eventRepository.findById(registration.getEventId()).orElse(null);
        if (event != null) {
            event.setRegisteredCount((int) activeRegistrations(event.getId()));
            eventRepository.save(event);
        }
        return Map.of("message", "Registration removed");
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> summary() {
        List<EventManagementEvent> events = eventRepository.findByDeletedFalseOrderByStartDateTimeAsc();
        LocalDateTime now = LocalDateTime.now();
        LocalDate today = LocalDate.now();
        Map<String, Long> byStatus = events.stream().collect(Collectors.groupingBy(
                e -> e.getStatus() == null ? "PLANNED" : e.getStatus().toUpperCase(Locale.ROOT),
                LinkedHashMap::new, Collectors.counting()));
        Map<String, Long> byType = events.stream().collect(Collectors.groupingBy(
                e -> e.getEventType() == null ? "OTHER" : e.getEventType().toUpperCase(Locale.ROOT),
                LinkedHashMap::new, Collectors.counting()));
        List<EventManagementEvent> upcoming = events.stream()
                .filter(e -> e.getStartDateTime() != null && e.getStartDateTime().isAfter(now.minusHours(2)))
                .filter(e -> !"CANCELLED".equalsIgnoreCase(e.getStatus()))
                .limit(6).toList();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalEvents", events.size());
        result.put("upcomingEvents", events.stream().filter(e -> e.getStartDateTime() != null
                && e.getStartDateTime().isAfter(now) && !"CANCELLED".equalsIgnoreCase(e.getStatus())).count());
        result.put("eventsThisMonth", events.stream().filter(e -> e.getStartDateTime() != null
                && e.getStartDateTime().getYear() == today.getYear()
                && e.getStartDateTime().getMonth() == today.getMonth()).count());
        result.put("completedEvents", byStatus.getOrDefault("COMPLETED", 0L));
        result.put("cancelledEvents", byStatus.getOrDefault("CANCELLED", 0L));
        result.put("confirmedEvents", byStatus.getOrDefault("CONFIRMED", 0L));
        result.put("totalRegistrations", registrationRepository.findByDeletedFalseOrderByIdDesc().stream()
                .filter(r -> !"CANCELLED".equalsIgnoreCase(r.getStatus())).count());
        result.put("attendedRegistrations", registrationRepository.findByDeletedFalseOrderByIdDesc().stream()
                .filter(r -> "ATTENDED".equalsIgnoreCase(r.getStatus())).count());
        result.put("byStatus", byStatus);
        result.put("byType", byType);
        result.put("upcoming", upcoming.stream().map(this::eventMap).toList());
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> calendar(String start, String end, Authentication authentication) {
        LocalDate fs = parseDate(start);
        LocalDate fe = parseDate(end);
        if (fs == null) {
            fs = LocalDate.now().withDayOfYear(1).minusMonths(1);
        }
        if (fe == null) {
            fe = LocalDate.now().plusYears(1).withDayOfYear(1).plusMonths(1);
        }
        boolean admin = ModulePermissionSyncService.isAdmin(authentication);
        Set<String> authorities = granted(authentication);
        User currentUser = resolveCurrentUser(authentication);
        boolean leaveAccess = admin || hasPathPrefix(authorities, "/v1/hr/leave");
        boolean payrollAccess = admin || hasPathPrefix(authorities, "/v1/hr/payroll");
        boolean projectAccess = admin || hasPathPrefix(authorities, "/v1/projects");
        boolean onboardingAccess = admin || hasPathPrefix(authorities, "/v1/hr/onboarding");
        boolean admissionsAccess = admin || (isStaffUser(currentUser)
                && (hasPathPrefix(authorities, "/api/v1/admissions")
                || hasPathPrefix(authorities, "/v1/admissions") || hasPathPrefix(authorities, "/v1/admission")));
        boolean examAccess = admin || hasPathPrefix(authorities, "/api/v1/exam")
                || hasPathPrefix(authorities, "/api/v1/ebm") || hasPathPrefix(authorities, "/v1/exams");
        boolean eventsAccess = admin || hasPathPrefix(authorities, "/v1/events");
        Long ownEmployeeId = currentUser != null && currentUser.getSourceType() == UserSourceType.EMPLOYEE
                ? currentUser.getSourceId() : null;
        List<Map<String, Object>> items = new ArrayList<>();

        for (EventManagementEvent event : eventRepository.findByDeletedFalseOrderByStartDateTimeAsc()) {
            if (event.getStartDateTime() == null || "CANCELLED".equalsIgnoreCase(event.getStatus())) continue;
            if (!canViewEvent(event, admin, eventsAccess, currentUser)) continue;
            LocalDate sd = event.getStartDateTime().toLocalDate();
            LocalDate ed = event.getEndDateTime() == null ? sd : event.getEndDateTime().toLocalDate();
            if (!overlaps(sd, ed, fs, fe)) continue;
            Map<String, Object> item = baseItem("event", event.getId(), "event", event.getTitle(), event.getDescription(),
                    sd, ed, event.getColor() == null ? eventColor(event.getEventType()) : event.getColor(),
                    eventsAccess ? "/events/list" : null, eventsAccess ? "View Event Details" : null);
            item.put("allDay", Boolean.TRUE.equals(event.getAllDay()));
            if (!Boolean.TRUE.equals(event.getAllDay())) {
                item.put("startTime", event.getStartDateTime().toLocalTime().toString());
                if (event.getEndDateTime() != null) item.put("endTime", event.getEndDateTime().toLocalTime().toString());
            }
            item.put("venue", event.getVenue());
            item.put("status", event.getStatus());
            item.put("category", event.getCategory());
            Map<String, Object> meta = new LinkedHashMap<>();
            meta.put("eventType", event.getEventType());
            meta.put("organizer", event.getOrganizer());
            meta.put("department", event.getDepartment());
            meta.put("registrations", event.getRegisteredCount());
            meta.put("capacity", event.getCapacity());
            meta.put("visibility", event.getVisibility());
            item.put("meta", meta);
            items.add(item);
        }

        LocalDate today = LocalDate.now();
        if (leaveAccess) {
            for (HumanResourceLeaveApplication leave : leaveApplicationRepository.findAll()) {
                if (leave.isDeleted() || leave.getStartDate() == null) continue;
                LocalDate sd = leave.getStartDate();
                LocalDate ed = leave.getEndDate() == null ? sd : leave.getEndDate();
                if (!overlaps(sd, ed, fs, fe)) continue;
                addLeaveItem(items, leave, true);
            }
        } else if (ownEmployeeId != null) {
            for (HumanResourceLeaveApplication leave : leaveApplicationRepository.findAll()) {
                if (leave.isDeleted() || leave.getStartDate() == null) continue;
                HumanResourceEmployee employee = leave.getEmployee();
                if (employee == null || !ownEmployeeId.equals(employee.getId())) continue;
                LocalDate sd = leave.getStartDate();
                LocalDate ed = leave.getEndDate() == null ? sd : leave.getEndDate();
                if (!ownUpcoming(ed, today)) continue;
                if (!overlaps(sd, ed, fs, fe)) continue;
                addLeaveItem(items, leave, false);
            }
        }

        if (admissionsAccess) {
        for (AdmissionAcademicYear year : academicYearRepository.findAll()) {
            if (year.isDeleted()) continue;
            String label = year.getYear() == null ? "" : String.valueOf(year.getYear().getYear());
            if (year.getSemesterStart() != null && overlapPoint(year.getSemesterStart(), fs, fe)) {
                Map<String, Object> item = baseItem("semester", year.getId(), "semester",
                        "Semester Start " + label, "Academic year semester opens", year.getSemesterStart(),
                        year.getSemesterStart(), "#0ea5e9", "/admissions", "View Admissions");
                item.put("allDay", true);
                items.add(item);
            }
            if (year.getSemesterEnd() != null && overlapPoint(year.getSemesterEnd(), fs, fe)) {
                Map<String, Object> item = baseItem("semester", year.getId(), "semester",
                        "Semester End " + label, "Academic year semester closes", year.getSemesterEnd(),
                        year.getSemesterEnd(), "#0284c7", "/admissions", "View Admissions");
                item.put("allDay", true);
                items.add(item);
            }
        }
        for (AdmissionSession session : admissionSessionRepository.findAll()) {
            if (session.isDeleted()) continue;
            if (session.getStartDate() != null && overlapPoint(session.getStartDate(), fs, fe)) {
                Map<String, Object> item = baseItem("intake", session.getId(), "semester",
                        "Intake Opens: " + (session.getName() == null ? "Admissions" : session.getName()),
                        "Applications open for intake", session.getStartDate(), session.getStartDate(),
                        "#6366f1", "/admissions", "View Admissions");
                item.put("allDay", true);
                items.add(item);
            }
            if (session.getEndDate() != null && overlapPoint(session.getEndDate(), fs, fe)) {
                Map<String, Object> item = baseItem("intake", session.getId(), "semester",
                        "Intake Closes: " + (session.getName() == null ? "Admissions" : session.getName()),
                        "Application deadline for intake", session.getEndDate(), session.getEndDate(),
                        "#4f46e5", "/admissions", "View Admissions");
                item.put("allDay", true);
                items.add(item);
            }
        }
        }

        if (payrollAccess) {
            for (HumanResourcePayrollPayPeriod period : payPeriodRepository.findAll()) {
                if (period.isDeleted() || period.getPayDate() == null || !overlapPoint(period.getPayDate(), fs, fe)) continue;
                String periodLabel = (period.getStartDate() == null ? "Period" : period.getStartDate().toString())
                        + " â†’ " + (period.getEndDate() == null ? period.getPayDate().toString() : period.getEndDate().toString());
                Map<String, Object> item = baseItem("payroll", period.getId(), "payroll",
                        "Payroll Scheduled", "Pay date for pay period " + periodLabel,
                        period.getPayDate(), period.getPayDate(), "#8b5cf6",
                        "/human-resource/payroll/payroll-pay-periods", "View Payroll Periods");
                item.put("allDay", true);
                Map<String, Object> meta = new LinkedHashMap<>();
                meta.put("payPeriodStart", period.getStartDate());
                meta.put("payPeriodEnd", period.getEndDate());
                meta.put("payDate", period.getPayDate());
                meta.put("periodType", period.getPeriodType() == null ? null : period.getPeriodType().name());
                item.put("meta", meta);
                items.add(item);
            }
        }

        if (projectAccess) {
            addProjectItems(items, fs, fe);
        }
        if (onboardingAccess) {
            addOnboardingItems(items, fs, fe);
        }

        if (examAccess) {
            for (ExamManagementExam exam : examRepository.findAll()) {
                if (exam.isDeleted() || exam.getStartTime() == null) continue;
                LocalDate sd = exam.getStartTime().toLocalDate();
                LocalDate ed = exam.getEndTime() == null ? sd : exam.getEndTime().toLocalDate();
                if (!overlaps(sd, ed, fs, fe)) continue;
                Map<String, Object> item = baseItem("exam", exam.getId(), "exam", "Exam: " + exam.getTitle(),
                        (exam.getCourse() == null ? "" : exam.getCourse().getCode() + " - " + exam.getCourse().getTitle())
                                + " - Status " + (exam.getStatus() == null ? "" : exam.getStatus().name()),
                        sd, ed, "#dc2626", "/exams", "View Exams");
                item.put("allDay", false);
                item.put("startTime", exam.getStartTime().toLocalTime().toString());
                if (exam.getEndTime() != null) item.put("endTime", exam.getEndTime().toLocalTime().toString());
                items.add(item);
            }
        }

        items.sort(Comparator.comparing((Map<String, Object> m) -> String.valueOf(m.get("startDate")))
                .thenComparing(m -> String.valueOf(m.getOrDefault("startTime", ""))));
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("start", fs.toString());
        result.put("end", fe.toString());
        result.put("canViewHr", leaveAccess);
        result.put("canViewPayroll", payrollAccess);
        result.put("canViewProjects", projectAccess);
        result.put("canViewOnboarding", onboardingAccess);
        result.put("canViewAdmissions", admissionsAccess);
        result.put("canViewExams", examAccess);
        result.put("canViewEvents", eventsAccess);
        result.put("canViewOwnLeave", !leaveAccess && ownEmployeeId != null);
        result.put("items", items);
        return result;
    }

    private void addLeaveItem(List<Map<String, Object>> items, HumanResourceLeaveApplication leave, boolean allowManage) {
        HumanResourceEmployee employee = leave.getEmployee();
        LocalDate sd = leave.getStartDate();
        LocalDate ed = leave.getEndDate() == null ? sd : leave.getEndDate();
        String employeeName = employee == null ? "Employee"
                : ((employee.getFirstname() == null ? "" : employee.getFirstname()) + " "
                + (employee.getLastname() == null ? "" : employee.getLastname())).trim();
        String status = leave.getStatus() == null ? "PENDING" : leave.getStatus().name();
        String leaveType = leave.getLeaveType() == null ? "Leave" : leave.getLeaveType().getName();
        String title = allowManage ? "On Leave: " + employeeName + " (" + leaveType + ")" : "Your Leave: " + leaveType;
        Map<String, Object> item = baseItem("leave", leave.getId(), "leave", title,
                (leave.getReason() == null ? leaveType : leave.getReason()) + " - Status: " + status,
                sd, ed, leaveColor(status),
                allowManage ? "/human-resource/leave/leave-request" : null,
                allowManage ? "View Leave Requests" : null);
        item.put("allDay", true);
        item.put("status", status);
        Map<String, Object> meta = new LinkedHashMap<>();
        meta.put("employeeId", employee == null ? null : employee.getId());
        meta.put("employeeName", employeeName);
        meta.put("leaveType", leaveType);
        meta.put("leaveStatus", status);
        meta.put("reason", leave.getReason());
        meta.put("ownLeave", !allowManage);
        item.put("meta", meta);
        items.add(item);
    }

    private boolean ownUpcoming(LocalDate endDate, LocalDate today) {
        return endDate != null && !endDate.isBefore(today);
    }

    private boolean canViewEvent(EventManagementEvent event, boolean admin, boolean eventsAccess, User currentUser) {
        if (admin) return true;
        String visibility = event.getVisibility() == null ? "PUBLIC"
                : event.getVisibility().trim().toUpperCase(Locale.ROOT);
        if (visibility.isEmpty() || "PUBLIC".equals(visibility)) return true;
        if ("INTERNAL".equals(visibility)) return eventsAccess;
        if ("PRIVATE".equals(visibility)) {
            if (!eventsAccess) return false;
            String username = currentUser == null ? null : currentUser.getUsername();
            String email = currentUser == null ? null : currentUser.getEmail();
            return (username != null && username.equalsIgnoreCase(event.getCreatedBy()))
                    || (email != null && email.equalsIgnoreCase(event.getOrganizerEmail()));
        }
        return eventsAccess;
    }

    private User resolveCurrentUser(Authentication authentication) {
        if (authentication == null) return null;
        Object principal = authentication.getPrincipal();
        return principal instanceof User user ? user : null;
    }

    private boolean isStaffUser(User user) {
        if (user == null || user.getUserGroups() == null) return false;
        return user.getUserGroups().stream()
                .anyMatch(group -> group.getName() != null && !"STUDENT".equalsIgnoreCase(group.getName()));
    }

    private void addProjectItems(List<Map<String, Object>> items, LocalDate fs, LocalDate fe) {
        try {
            jdbcTemplate.query("select id, title, status, progress, due_date from project_milestone where deleted = false and tenant_id = ? and due_date between ? and ?",
                    rs -> {
                        LocalDate due = rs.getDate("due_date").toLocalDate();
                        Map<String, Object> item = baseItem("milestone", rs.getLong("id"), "project",
                                "Project Milestone: " + rs.getString("title"),
                                "Status: " + rs.getString("status") + " Â· Progress " + rs.getInt("progress") + "%",
                                due, due, "#f59e0b", "/projects", "View Projects");
                        item.put("allDay", true);
                        item.put("status", rs.getString("status"));
                        items.add(item);
                    }, TenantContext.getInstituteId(), Date.valueOf(fs), Date.valueOf(fe));
            jdbcTemplate.query("select id, title, status, priority, due_date from project_task where deleted = false and tenant_id = ? and due_date between ? and ?",
                    rs -> {
                        LocalDate due = rs.getDate("due_date").toLocalDate();
                        Map<String, Object> item = baseItem("task", rs.getLong("id"), "project",
                                "Project Task Due: " + rs.getString("title"),
                                "Status: " + rs.getString("status") + " Â· Priority " + rs.getString("priority"),
                                due, due, "#f97316", "/projects", "View Projects");
                        item.put("allDay", true);
                        item.put("status", rs.getString("status"));
                        items.add(item);
                    }, TenantContext.getInstituteId(), Date.valueOf(fs), Date.valueOf(fe));
        } catch (Exception ex) {
            log.warn("Project calendar data unavailable: {}", ex.getMessage());
        }
    }

    private void addOnboardingItems(List<Map<String, Object>> items, LocalDate fs, LocalDate fe) {
        try {
            jdbcTemplate.query("select t.id, t.title, t.status, t.due_date, c.id as case_id, c.employee_id, c.employee_name "
                            + "from hr_onboarding_task t left join hr_onboarding_case c on c.id = t.case_id "
                            + "where t.deleted = false and t.tenant_id = ? and t.due_date between ? and ? and (t.status is null or upper(t.status) <> 'COMPLETED')",
                    rs -> {
                        LocalDate due = rs.getDate("due_date").toLocalDate();
                        String employeeName = rs.getString("employee_name");
                        Map<String, Object> item = baseItem("onboarding", rs.getLong("id"), "onboarding",
                                "Onboarding Task: " + rs.getString("title"),
                                (employeeName == null || employeeName.isBlank() ? "" : employeeName + " Â· ")
                                        + "Due " + due + " Â· " + rs.getString("status"),
                                due, due, "#10b981", "/human-resource/hr/onboarding", "View Onboarding");
                        item.put("allDay", true);
                        item.put("status", rs.getString("status"));
                        Map<String, Object> meta = new LinkedHashMap<>();
                        meta.put("employeeId", rs.getObject("employee_id"));
                        meta.put("employeeName", employeeName);
                        meta.put("caseId", rs.getObject("case_id"));
                        item.put("meta", meta);
                        items.add(item);
                    }, TenantContext.getInstituteId(), Date.valueOf(fs), Date.valueOf(fe));
        } catch (Exception ex) {
            log.warn("Onboarding calendar data unavailable: {}", ex.getMessage());
        }
    }

    private EventManagementEvent requireEvent(Long id) {
        return eventRepository.findById(id).filter(e -> !e.isDeleted())
                .orElseThrow(() -> new RecordNotFoundException("Event not found: " + id));
    }

    private long activeRegistrations(Long eventId) {
        return registrationRepository.findByEventIdAndDeletedFalseOrderByIdDesc(eventId).stream()
                .filter(r -> !"CANCELLED".equalsIgnoreCase(r.getStatus())).count();
    }

    private void apply(EventManagementEvent event, Map<String, Object> body) {
        if (body == null) throw new InvalidRequestException("Event payload is required");
        String title = str(body.get("title"));
        if (title == null) throw new InvalidRequestException("Event title is required");
        LocalDateTime start = parseDateTime(body.get("startDateTime"), body.get("startDate"), body.get("startTime"), null);
        if (start == null) throw new InvalidRequestException("Start date/time is required");
        boolean allDay = toBoolean(body.get("allDay"));
        LocalDateTime end = parseDateTime(body.get("endDateTime"), body.get("endDate"), body.get("endTime"),
                allDay ? LocalTime.of(23, 59) : null);
        if (end == null) end = allDay ? start.toLocalDate().atTime(23, 59) : start.plusHours(1);
        if (end.isBefore(start)) throw new InvalidRequestException("End date/time must be after start date/time");
        event.setTitle(title);
        event.setDescription(str(body.get("description")));
        event.setEventType(normalizeStatus(str(body.get("eventType")), TYPES, "MEETING"));
        event.setCategory(str(body.get("category")));
        event.setStartDateTime(start);
        event.setEndDateTime(end);
        event.setAllDay(allDay);
        event.setVenue(str(body.get("venue")));
        event.setOrganizer(str(body.get("organizer")));
        event.setOrganizerEmail(str(body.get("organizerEmail")));
        event.setDepartment(str(body.get("department")));
        event.setCampusName(str(body.get("campusName")));
        event.setVisibility(normalizeStatus(str(body.get("visibility")), List.of("PUBLIC", "INTERNAL", "PRIVATE"), "PUBLIC"));
        event.setStatus(normalizeStatus(str(body.get("status")), STATUSES, "PLANNED"));
        event.setCapacity(toInteger(body.get("capacity")));
        event.setRequiresRegistration(toBoolean(body.get("requiresRegistration")));
        event.setRegistrationDeadline(parseDate(body.get("registrationDeadline")));
        String color = str(body.get("color"));
        event.setColor(color == null ? eventColor(event.getEventType()) : color);
        event.setNotes(str(body.get("notes")));
    }

    private Map<String, Object> eventMap(EventManagementEvent e) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", e.getId());
        map.put("title", e.getTitle());
        map.put("description", e.getDescription());
        map.put("eventType", e.getEventType());
        map.put("category", e.getCategory());
        map.put("startDateTime", e.getStartDateTime());
        map.put("endDateTime", e.getEndDateTime());
        map.put("allDay", Boolean.TRUE.equals(e.getAllDay()));
        map.put("venue", e.getVenue());
        map.put("organizer", e.getOrganizer());
        map.put("organizerEmail", e.getOrganizerEmail());
        map.put("department", e.getDepartment());
        map.put("campusName", e.getCampusName());
        map.put("visibility", e.getVisibility());
        map.put("status", e.getStatus());
        map.put("capacity", e.getCapacity());
        map.put("registeredCount", e.getRegisteredCount() == null ? 0 : e.getRegisteredCount());
        map.put("requiresRegistration", Boolean.TRUE.equals(e.getRequiresRegistration()));
        map.put("registrationDeadline", e.getRegistrationDeadline());
        map.put("color", e.getColor());
        map.put("notes", e.getNotes());
        map.put("createdDate", e.getCreatedDate());
        map.put("active", e.isActive());
        return map;
    }

    private Map<String, Object> registrationMap(EventManagementRegistration r) {
        return registrationMap(r, eventRepository.findById(r.getEventId()).orElse(null));
    }

    private Map<String, Object> registrationMap(EventManagementRegistration r, EventManagementEvent event) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", r.getId());
        map.put("eventId", r.getEventId());
        map.put("eventTitle", event == null ? null : event.getTitle());
        map.put("eventStartDateTime", event == null ? null : event.getStartDateTime());
        map.put("attendeeName", r.getAttendeeName());
        map.put("email", r.getEmail());
        map.put("phone", r.getPhone());
        map.put("organization", r.getOrganization());
        map.put("status", r.getStatus());
        map.put("registrationDate", r.getRegistrationDate());
        map.put("attendedAt", r.getAttendedAt());
        map.put("notes", r.getNotes());
        return map;
    }

    private Map<String, Object> baseItem(String source, Long sourceId, String type, String title, String description,
                                         LocalDate startDate, LocalDate endDate, String color, String route, String actionLabel) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("id", source + "-" + sourceId);
        item.put("source", source);
        item.put("sourceId", sourceId);
        item.put("type", type);
        item.put("title", title);
        item.put("description", description);
        item.put("startDate", startDate == null ? null : startDate.toString());
        item.put("endDate", endDate == null ? (startDate == null ? null : startDate.toString()) : endDate.toString());
        item.put("allDay", true);
        item.put("color", color);
        item.put("route", route);
        item.put("actionLabel", actionLabel);
        return item;
    }

    private boolean overlaps(LocalDate start, LocalDate end, LocalDate rangeStart, LocalDate rangeEnd) {
        if (start == null) return false;
        LocalDate effectiveEnd = end == null ? start : end;
        return !effectiveEnd.isBefore(rangeStart) && !start.isAfter(rangeEnd);
    }

    private boolean overlapPoint(LocalDate date, LocalDate rangeStart, LocalDate rangeEnd) {
        return date != null && !date.isBefore(rangeStart) && !date.isAfter(rangeEnd);
    }

    private String leaveColor(String status) {
        return switch (status == null ? "" : status.toUpperCase(Locale.ROOT)) {
            case "APPROVED" -> "#22c55e";
            case "REJECTED" -> "#ef4444";
            default -> "#3b9cff";
        };
    }

    private String eventColor(String type) {
        return switch (type == null ? "" : type.toUpperCase(Locale.ROOT)) {
            case "CONFERENCE" -> "#8b5cf6";
            case "WORKSHOP" -> "#f59e0b";
            case "ACADEMIC" -> "#0ea5e9";
            case "SPORTS" -> "#22c55e";
            case "CEREMONY" -> "#ec4899";
            default -> "#2563eb";
        };
    }

    private String normalizeStatus(String value, List<String> allowed, String fallback) {
        if (value == null || value.isBlank()) return fallback;
        String upper = value.trim().toUpperCase(Locale.ROOT).replace(' ', '_');
        return allowed.contains(upper) ? upper : fallback;
    }

    private String str(Object o) {
        if (o == null) return null;
        String s = String.valueOf(o).trim();
        return s.isEmpty() ? null : s;
    }

    private boolean toBoolean(Object o) {
        if (o instanceof Boolean b) return b;
        return o != null && ("true".equalsIgnoreCase(String.valueOf(o)) || "1".equals(String.valueOf(o)));
    }

    private Integer toInteger(Object o) {
        if (o == null || String.valueOf(o).isBlank()) return null;
        try {
            return (int) Math.round(Double.parseDouble(String.valueOf(o)));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private Long toLong(Object o) {
        if (o == null || String.valueOf(o).isBlank()) return null;
        try {
            return Long.parseLong(String.valueOf(o).trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private LocalDate parseDate(Object o) {
        String s = str(o);
        if (s == null) return null;
        try {
            if (s.length() >= 10 && Character.isDigit(s.charAt(0))) {
                return LocalDate.parse(s.substring(0, 10));
            }
        } catch (DateTimeParseException ignored) {
        }
        return null;
    }

    private LocalDateTime parseDateTime(Object dateTimeObj, Object dateObj, Object timeObj, LocalTime defaultTime) {
        String dt = str(dateTimeObj);
        if (dt != null) {
            try {
                return LocalDateTime.parse(dt.replace(' ', 'T'));
            } catch (DateTimeParseException ignored) {
                LocalDate d = parseDate(dt);
                if (d != null) {
                    LocalTime t = parseTime(timeObj);
                    return d.atTime(t == null ? (defaultTime == null ? LocalTime.MIDNIGHT : defaultTime) : t);
                }
            }
        }
        LocalDate d = parseDate(dateObj);
        if (d == null) return null;
        LocalTime t = parseTime(timeObj);
        return d.atTime(t == null ? (defaultTime == null ? LocalTime.of(9, 0) : defaultTime) : t);
    }

    private LocalTime parseTime(Object o) {
        String s = str(o);
        if (s == null) return null;
        try {
            return LocalTime.parse(s);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    private Set<String> granted(Authentication authentication) {
        if (authentication == null) return Set.of();
        return authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority).collect(Collectors.toSet());
    }

    private boolean hasPathPrefix(Set<String> authorities, String prefix) {
        if (prefix == null || prefix.isBlank()) return false;
        return authorities.stream().anyMatch(a -> {
            String path = authorityPath(a);
            return !path.isEmpty() && (path.equals(prefix) || path.startsWith(prefix + "/"));
        });
    }

    private String authorityPath(String authority) {
        if (authority == null) return "";
        int methodSeparator = authority.indexOf(':');
        if (methodSeparator < 0) return "";
        int pathStart = authority.indexOf(':', methodSeparator + 1);
        if (pathStart < 0) return "";
        String path = authority.substring(pathStart + 1);
        if (path.length() > 1 && path.endsWith("/")) {
            path = path.substring(0, path.length() - 1);
        }
        return path;
    }
}

