package com.edupack.seed;

import com.edupack.admission.Models.AdmissionAcademicYear;
import com.edupack.admission.Models.AdmissionInterview;
import com.edupack.admission.Models.AdmissionOffer;
import com.edupack.admission.Models.AdmissionProgram;
import com.edupack.admission.Models.AdmissionSemester;
import com.edupack.admission.Models.AdmissionSession;
import com.edupack.admission.Models.AdmissionStage;
import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.admission.Models.Enums.ApplictionProgress;
import com.edupack.admission.Repositories.AdmissionAcademicYearRepository;
import com.edupack.admission.Repositories.AdmissionInterviewRepository;
import com.edupack.admission.Repositories.AdmissionOfferRepository;
import com.edupack.admission.Repositories.AdmissionProgramRepository;
import com.edupack.admission.Repositories.AdmissionSemesterRepository;
import com.edupack.admission.Repositories.AdmissionSessionRepository;
import com.edupack.admission.Repositories.AdmissionStageRepository;
import com.edupack.admission.Repositories.AdmissionStudentRepository;
import com.edupack.commons.enums.Gender;
import com.edupack.curriculummanagement.Models.CurriculumCourse;
import com.edupack.curriculummanagement.Models.CurriculumProgram;
import com.edupack.parameters.campus.Models.Campus;
import com.edupack.usermanager.user.model.User;
import com.edupack.usermanager.user.model.enums.UserSourceType;
import com.edupack.workspace.models.StudentCourseEnrollment;
import com.edupack.workspace.repositories.StudentEnrollmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Slf4j
@Component
@RequiredArgsConstructor
public class AdmissionsSeeder {

    private final SeedContext context;
    private final SeedHelpers helpers;
    private final AdmissionStudentRepository studentRepository;
    private final AdmissionProgramRepository admissionProgramRepository;
    private final AdmissionOfferRepository offerRepository;
    private final AdmissionSessionRepository sessionRepository;
    private final AdmissionAcademicYearRepository academicYearRepository;
    private final AdmissionSemesterRepository semesterRepository;
    private final AdmissionStageRepository stageRepository;
    private final AdmissionInterviewRepository interviewRepository;
    private final StudentEnrollmentRepository enrollmentRepository;

    private record StudentSpec(String first, String last, String prog, String state, String gender, String campusCode) {
    }

    public void seed() {
        AdmissionSemester semester = semesterRepository.findAllByDeletedIsFalse().stream()
                .filter(s -> "Semester 1 2026".equalsIgnoreCase(s.getName()))
                .findFirst()
                .orElseGet(() -> {
                    AdmissionSemester created = new AdmissionSemester();
                    created.setName("Semester 1 2026");
                    created.setDescription("First semester 2026");
                    return semesterRepository.save(created);
                });
        AdmissionAcademicYear academicYear = academicYearRepository.findAll().stream()
                .filter(a -> !a.isDeleted()).findFirst()
                .orElseGet(() -> {
                    AdmissionAcademicYear created = new AdmissionAcademicYear();
                    created.setYear(LocalDate.of(2026, 1, 1));
                    created.setSemester(new ArrayList<>(List.of(semester)));
                    created.setSemesterStart(LocalDate.of(2026, 2, 1));
                    created.setSemesterEnd(LocalDate.of(2026, 6, 30));
                    return academicYearRepository.save(created);
                });
        AdmissionSession session = sessionRepository.findAll().stream()
                .filter(s -> !s.isDeleted() && "2026 Intake".equalsIgnoreCase(s.getName()))
                .findFirst()
                .orElseGet(() -> {
                    AdmissionSession created = new AdmissionSession();
                    created.setName("2026 Intake");
                    created.setAcademicYear(academicYear);
                    created.setStartDate(LocalDate.now().minusDays(60));
                    created.setEndDate(LocalDate.now().plusDays(30));
                    created.setApplicationFeeAmount(50.0);
                    created.setStatus("Open");
                    return sessionRepository.save(created);
                });
        for (CurriculumProgram program : context.getProgrammes().values()) {
            AdmissionProgram admissionProgram = admissionProgramRepository.findAll().stream()
                    .filter(a -> !a.isDeleted() && a.getProgram() != null
                            && Objects.equals(a.getProgram().getId(), program.getId()))
                    .findFirst()
                    .orElseGet(() -> {
                        AdmissionProgram created = new AdmissionProgram();
                        created.setProgram(program);
                        created.setApplicationStartDate(LocalDate.now().minusDays(60));
                        created.setApplicationClosingDate(LocalDate.now().plusDays(30));
                        return admissionProgramRepository.save(created);
                    });
            context.getAdmissionPrograms().put(program.getId(), admissionProgram);
        }
        List<AdmissionStage> stages = new ArrayList<>(stageRepository.findAll().stream()
                .filter(s -> !s.isDeleted())
                .sorted(Comparator.comparing(s -> s.getPriority() == null ? 0 : s.getPriority())).toList());
        if (stages.isEmpty()) {
            String[] names = {"Application Review", "Interview", "Admission Decision"};
            for (int i = 0; i < names.length; i++) {
                AdmissionStage stage = new AdmissionStage();
                stage.setName(names[i]);
                stage.setPriority(i + 1);
                stage.setDescription(names[i]);
                stages.add(stageRepository.save(stage));
            }
        }
        AdmissionStage firstStage = stages.get(0);

        List<StudentSpec> specs = List.of(
                new StudentSpec("Tariro", "Chikafu", "BSC-CS", "MATRICULATED", "FEMALE", "MAIN"),
                new StudentSpec("Kudzai", "Nyathi", "BCOM-ACC", "MATRICULATED", "MALE", "MAIN"),
                new StudentSpec("Rutendo", "Moyo", "BCOM-BM", "MATRICULATED", "FEMALE", "CITY"),
                new StudentSpec("Simbarashe", "Ncube", "BED", "MATRICULATED", "MALE", "MAIN"),
                new StudentSpec("Nyaradzo", "Dube", "BSC-CS", "MATRICULATED", "FEMALE", "CITY"),
                new StudentSpec("Tatenda", "Mutasa", "BCOM-ACC", "MATRICULATED", "MALE", "MAIN"),
                new StudentSpec("Vimbai", "Sibanda", "BCOM-BM", "OFFER_GENERATED", "FEMALE", "CITY"),
                new StudentSpec("Blessing", "Mapfumo", "BED", "OFFER_GENERATED", "MALE", "MAIN"),
                new StudentSpec("Chiedza", "Zhou", "BSC-CS", "INTERVIEW_SCHEDULED", "FEMALE", "MAIN"),
                new StudentSpec("Tafadzwa", "Gumbo", "BCOM-ACC", "UNDER_REVIEW", "MALE", "CITY"),
                new StudentSpec("Ropafadzo", "Mhere", "BCOM-BM", "SUBMITTED", "FEMALE", "MAIN"),
                new StudentSpec("Munyaradzi", "Kembo", "BED", "REJECTED", "MALE", "MAIN"));

        int index = 1;
        for (StudentSpec spec : specs) {
            CurriculumProgram programme = context.getProgrammes().get(spec.prog());
            AdmissionProgram admissionProgram = context.getAdmissionPrograms().get(programme.getId());
            Campus campus = "CITY".equals(spec.campusCode()) ? context.getCityCampus() : context.getMainCampus();
            String email = spec.first().toLowerCase(Locale.ROOT) + "." + spec.last().toLowerCase(Locale.ROOT)
                    + "@student.edupack.local";

            AdmissionStudent student = new AdmissionStudent();
            student.setFirstname(spec.first());
            student.setLastname(spec.last());
            student.setGender("FEMALE".equals(spec.gender()) ? Gender.FEMALE : Gender.MALE);
            student.setNationalId("63-" + String.format("%06d", 200000 + index) + "-S-" + String.format("%02d", index));
            student.setNationality("Zimbabwean");
            student.setEmail(email);
            student.setContact("0782" + String.format("%06d", index));
            student.setAltcontact("0783" + String.format("%06d", index));
            student.setPhysicalAddress("Harare, Zimbabwe");
            student.setApplicationDate(LocalDate.now().minusDays(25 - index));
            student.setApplicationCode("APP-2026-" + String.format("%03d", index));
            student.setProgram(admissionProgram);
            student.setSession(session);
            student.setStage(firstStage);
            student.setPipelineStatus(spec.state());
            boolean admitted = "MATRICULATED".equals(spec.state());
            student.setStudentNumber(admitted ? "STU-2026-" + String.format("%03d", index) : null);
            student.setIs_active(admitted);
            student.setApplicationStatus(switch (spec.state()) {
                case "MATRICULATED", "OFFER_GENERATED" -> ApplictionProgress.Accepted;
                case "INTERVIEW_SCHEDULED", "UNDER_REVIEW" -> ApplictionProgress.Processing;
                case "REJECTED" -> ApplictionProgress.Rejected;
                case "PAYMENT_PENDING" -> ApplictionProgress.OnHold;
                default -> ApplictionProgress.NewApplicant;
            });
            student = studentRepository.save(student);

            if (spec.state().equals("OFFER_GENERATED") || admitted) {
                AdmissionOffer offer = new AdmissionOffer();
                offer.setStudent(student);
                offer.setProgram(admissionProgram);
                offer.setDateIssued(LocalDate.now().minusDays(5));
                offer.setExpiryDate(LocalDate.now().plusDays(14));
                offer.setStatus(admitted ? "Accepted" : "Generated");
                offerRepository.save(offer);
            }
            if ("INTERVIEW_SCHEDULED".equals(spec.state())) {
                AdmissionInterview interview = new AdmissionInterview();
                interview.setStudent(student);
                interview.setProgram(admissionProgram);
                interview.setScheduledDate(LocalDateTime.now().plusDays(3).withHour(10).withMinute(0));
                interview.setInterviewer("Academic Dean");
                interview.setLocation("Admissions Office");
                interview.setStatus("SCHEDULED");
                interviewRepository.save(interview);
            }
            if (admitted) {
                context.getAdmittedStudents().add(student);
                User user = helpers.ensureUser(email, email, context.getGroups().get("STUDENT"),
                        UserSourceType.STUDENT, student.getId(), campus);
                context.getStudentUsers().put(email, user);
                List<CurriculumCourse> programmeCourses = context.getCoursesByProgramme().getOrDefault(spec.prog(), List.of());
                for (int c = 0; c < Math.min(4, programmeCourses.size()); c++) {
                    StudentCourseEnrollment enrollment = new StudentCourseEnrollment();
                    enrollment.setStudentId(student.getId());
                    enrollment.setCourseId(programmeCourses.get(c).getId());
                    enrollment.setAcademicYearId(academicYear.getId());
                    enrollment.setSemesterId(semester.getId());
                    enrollment.setCampusId(campus.getId());
                    enrollment.setStatus("ENROLLED");
                    enrollment.setCredits(3);
                    enrollment.setEnrolledDate(LocalDate.now().minusDays(10));
                    enrollmentRepository.save(enrollment);
                }
            }
            index++;
        }
        log.info("[demo-seed] Admissions: {} applicants/students, {} matriculated, {} library borrowers ready",
                specs.size(), context.getAdmittedStudents().size(), context.getStudentUsers().size());
    }
}
