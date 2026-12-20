package com.edupack.seed;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Hr.context.Repositories.HumanResourceEmployeeRepository;
import com.edupack.Payroll.context.Models.HumanResourcePayrollPayPeriod;
import com.edupack.Payroll.context.Repositories.HumanResourcePayrollPayPeriodRepository;
import com.edupack.admission.Models.AdmissionAcademicYear;
import com.edupack.admission.Models.AdmissionSemester;
import com.edupack.admission.Repositories.AdmissionAcademicYearRepository;
import com.edupack.eventmanagement.model.EventManagementEvent;
import com.edupack.eventmanagement.model.EventManagementRegistration;
import com.edupack.eventmanagement.repository.EventManagementEventRepository;
import com.edupack.eventmanagement.repository.EventManagementRegistrationRepository;
import com.edupack.parameters.campus.Models.Campus;
import com.edupack.parameters.campus.Repositories.CampusRepository;
import com.edupack.usermanager.user.model.User;
import com.edupack.usermanager.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class EventManagementSeeder {

    private final EventManagementEventRepository eventRepository;
    private final EventManagementRegistrationRepository registrationRepository;
    private final HumanResourceEmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final CampusRepository campusRepository;
    private final HumanResourcePayrollPayPeriodRepository payPeriodRepository;
    private final AdmissionAcademicYearRepository academicYearRepository;

    public void seed() {
        seedPayrollPeriods();
        seedAcademicCalendar();
        seedEvents();
        log.info("[demo-seed] Event Management: {} events, {} registrations, {} payroll periods",
                eventRepository.count(), registrationRepository.count(), payPeriodRepository.count());
    }

    private void seedPayrollPeriods() {
        if (payPeriodRepository.count() > 0) {
            return;
        }
        LocalDate today = LocalDate.now();
        LocalDate firstThisMonth = today.withDayOfMonth(1);
        LocalDate lastThisMonth = today.withDayOfMonth(today.lengthOfMonth());
        LocalDate firstNext = firstThisMonth.plusMonths(1);
        LocalDate lastNext = firstNext.withDayOfMonth(firstNext.lengthOfMonth());
        LocalDate firstPrev = firstThisMonth.minusMonths(1);
        LocalDate lastPrev = firstPrev.withDayOfMonth(firstPrev.lengthOfMonth());

        createPayPeriod(firstPrev, lastPrev, lastPrev.plusDays(2));
        createPayPeriod(firstThisMonth, lastThisMonth, today.plusDays(5));
        createPayPeriod(firstNext, lastNext, lastNext.plusDays(2));
    }

    private void createPayPeriod(LocalDate start, LocalDate end, LocalDate payDate) {
        HumanResourcePayrollPayPeriod period = new HumanResourcePayrollPayPeriod();
        period.setStartDate(start);
        period.setEndDate(end);
        period.setPayDate(payDate);
        payPeriodRepository.save(period);
    }

    private void seedAcademicCalendar() {
        boolean hasCurrentSemester = academicYearRepository.findAll().stream()
                .filter(a -> !a.isDeleted())
                .anyMatch(a -> a.getSemesterStart() != null && a.getSemesterEnd() != null
                        && !a.getSemesterEnd().isBefore(LocalDate.now().minusMonths(1))
                        && !a.getSemesterStart().isAfter(LocalDate.now().plusMonths(6)));
        if (!hasCurrentSemester) {
            AdmissionAcademicYear year = new AdmissionAcademicYear();
            year.setYear(LocalDate.of(LocalDate.now().getYear() + 1, 1, 1));
            year.setSemester(new ArrayList<>());
            year.setSemesterStart(LocalDate.now().plusDays(14));
            year.setSemesterEnd(LocalDate.now().plusMonths(6));
            academicYearRepository.save(year);
        }
    }

    private void seedEvents() {
        if (eventRepository.count() > 0) {
            return;
        }
        List<HumanResourceEmployee> employees = employeeRepository.findAll();
        List<Campus> campuses = campusRepository.findAll();
        LocalDate today = LocalDate.now();
        String campusName = campuses.isEmpty() ? "Main Campus" : campuses.get(0).getName();
        String[] organizers = employees.stream()
                .limit(6)
                .map(e -> ((e.getFirstname() == null ? "" : e.getFirstname()) + " "
                        + (e.getLastname() == null ? "" : e.getLastname())).trim())
                .toArray(String[]::new);
        if (organizers.length == 0) {
            organizers = new String[]{"Events Office"};
        }
        String[] organizerEmails = employees.stream().limit(6)
                .map(HumanResourceEmployee::getEmail).toArray(String[]::new);

        // {title, description, type, category, dayOffset, startHour, durationHours, venue, status, capacity, requiresRegistration, color}
        Object[][] specs = {
                {"University Council Meeting", "Quarterly meeting of the University Council to review institutional performance and governance.", "MEETING", "Governance", 0, 9, 3, "Council Boardroom", "CONFIRMED", 30, false, "#2563eb"},
                {"Annual Research Symposium", "Showcase of staff and student research outputs with keynote speakers and panel discussions.", "CONFERENCE", "Research", 3, 8, 8, "Main Campus Auditorium", "CONFIRMED", 300, true, "#8b5cf6"},
                {"Curriculum Review Workshop", "Departmental workshop to review semester curricula, moderation and assessment plans.", "WORKSHOP", "Academic", 5, 10, 4, "Teaching Resource Centre", "PLANNED", 60, true, "#f59e0b"},
                {"Graduation Ceremony 2026", "Official graduation and conferment ceremony for the 2026 graduating class.", "CEREMONY", "Academic", 10, 9, 5, "Main Campus Great Hall", "PLANNED", 800, true, "#ec4899"},
                {"Inter-Faculty Sports Gala", "Annual sports day with football, netball, athletics and cultural performances.", "SPORTS", "Sports & Culture", 14, 8, 9, "University Sports Grounds", "PLANNED", 500, true, "#22c55e"},
                {"ICT Systems Training", "Practical training on the Edupack ERP, cybersecurity awareness and digital records.", "WORKSHOP", "Administration", 7, 9, 4, "ICT Computer Lab", "CONFIRMED", 45, true, "#0ea5e9"},
                {"Staff Health and Wellness Day", "Free health screening, wellness talks and fitness activities for staff.", "OTHER", "Student Affairs", 21, 8, 6, "Main Campus Clinic Grounds", "PLANNED", 200, true, "#14b8a6"},
                {"New Student Orientation", "Orientation session introducing students to academic life, support services and campus facilities.", "ACADEMIC", "Student Affairs", 12, 9, 4, "Main Campus Auditorium", "PLANNED", 400, true, "#3b82f6"},
                {"Finance Committee Review", "Monthly review of budget execution, procurement and cash-flow positions.", "MEETING", "Administration", -5, 10, 2, "Finance Boardroom", "COMPLETED", 25, false, "#6366f1"},
                {"Library Open Access Day", "Awareness day for digital library resources and research databases.", "OTHER", "Academic", -10, 10, 5, "Main Library", "COMPLETED", 150, false, "#0891b2"},
                {"Postponed Alumni Homecoming", "Cancelled due to venue refurbishment; rescheduled date to be communicated.", "CULTURAL", "Community", 18, 14, 6, "Great Hall", "CANCELLED", 300, true, "#ef4444"}
        };
        List<EventManagementEvent> created = new ArrayList<>();
        int idx = 0;
        for (Object[] s : specs) {
            EventManagementEvent event = new EventManagementEvent();
            event.setTitle((String) s[0]);
            event.setDescription((String) s[1]);
            event.setEventType((String) s[2]);
            event.setCategory((String) s[3]);
            LocalDate date = today.plusDays(((Number) s[4]).intValue());
            int hour = ((Number) s[5]).intValue();
            int duration = ((Number) s[6]).intValue();
            event.setStartDateTime(LocalDateTime.of(date, LocalTime.of(hour, 0)));
            event.setEndDateTime(LocalDateTime.of(date, LocalTime.of(Math.min(23, hour + duration), 0)));
            event.setAllDay(false);
            event.setVenue((String) s[7]);
            event.setStatus((String) s[8]);
            event.setCapacity(((Number) s[9]).intValue());
            event.setRequiresRegistration((Boolean) s[10]);
            event.setColor((String) s[11]);
            event.setOrganizer(organizers[idx % organizers.length]);
            event.setOrganizerEmail(organizerEmails.length == 0 ? null : organizerEmails[idx % organizerEmails.length]);
            event.setDepartment(idx % 2 == 0 ? "Administration" : "Academic Affairs");
            event.setCampusName(campusName);
            event.setVisibility("PUBLIC");
            event.setRegistrationDeadline(date.minusDays(2));
            event.setNotes("Seeded institutional event");
            event = eventRepository.save(event);
            created.add(event);
            idx++;
        }

        List<User> users = userRepository.findAll();
        String[] organizations = {"Edupack University", "Student Representative Council", "Faculty of Science", "Finance Department", "Alumni Association"};
        int regIndex = 0;
        for (int e = 0; e < Math.min(5, created.size()); e++) {
            EventManagementEvent event = created.get(e);
            if (!Boolean.TRUE.equals(event.getRequiresRegistration())) {
                continue;
            }
            int regs = 3 + (e % 3);
            int active = 0;
            for (int r = 0; r < regs && r < users.size(); r++) {
                User user = users.get((e * 3 + r) % users.size());
                EventManagementRegistration registration = new EventManagementRegistration();
                registration.setEventId(event.getId());
                String username = user.getUsername() == null ? "attendee" : user.getUsername();
                registration.setAttendeeName(username.contains("@") ? username.substring(0, username.indexOf('@')) : username);
                registration.setEmail(user.getEmail());
                registration.setPhone("077" + String.format("%07d", 1000000 + regIndex));
                registration.setOrganization(organizations[regIndex % organizations.length]);
                String status = "COMPLETED".equalsIgnoreCase(event.getStatus())
                        ? "ATTENDED" : (regIndex % 9 == 8 ? "CANCELLED" : (regIndex % 4 == 3 ? "ATTENDED" : "REGISTERED"));
                registration.setStatus(status);
                registration.setRegistrationDate(LocalDateTime.now().minusDays(3 + (regIndex % 5)));
                if ("ATTENDED".equals(status)) {
                    registration.setAttendedAt(event.getStartDateTime());
                }
                registration.setNotes("Seeded event registration");
                registrationRepository.save(registration);
                if (!"CANCELLED".equals(status)) {
                    active++;
                }
                regIndex++;
            }
            event.setRegisteredCount(active);
            eventRepository.save(event);
        }
    }
}
