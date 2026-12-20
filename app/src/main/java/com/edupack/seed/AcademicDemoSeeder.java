package com.edupack.seed;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Hr.context.Repositories.HumanResourceEmployeeRepository;
import com.edupack.admission.Models.AdmissionAcademicYear;
import com.edupack.admission.Models.AdmissionInterview;
import com.edupack.admission.Models.AdmissionApplicantDocument;
import com.edupack.admission.Models.AdmissionProgram;
import com.edupack.admission.Models.AdmissionProgramQuota;
import com.edupack.admission.Models.AdmissionSelectionCritea;
import com.edupack.admission.Models.AdmissionSession;
import com.edupack.admission.Models.AdmissionStage;
import com.edupack.admission.Models.AdmissionStageApprover;
import com.edupack.admission.Models.AdmissionStageHistory;
import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.admission.Models.AdmissionStudentNextOfKeen;
import com.edupack.admission.Models.AdmissionStudentQualification;
import com.edupack.admission.Repositories.AdmissionAcademicYearRepository;
import com.edupack.admission.Repositories.AdmissionApplicantDocumentRepository;
import com.edupack.admission.Repositories.AdmissionInterviewRepository;
import com.edupack.admission.Repositories.AdmissionProgramQuotaRepository;
import com.edupack.admission.Repositories.AdmissionProgramRepository;
import com.edupack.admission.Repositories.AdmissionSelectionCriteriaRepository;
import com.edupack.admission.Repositories.AdmissionSessionRepository;
import com.edupack.admission.Repositories.AdmissionStageApproverRepository;
import com.edupack.admission.Repositories.AdmissionStageHistoryRepository;
import com.edupack.admission.Repositories.AdmissionStageRepository;
import com.edupack.admission.Repositories.AdmissionStudentNextOfKeenRepository;
import com.edupack.admission.Repositories.AdmissionStudentQualificationRepository;
import com.edupack.admission.Repositories.AdmissionStudentRepository;
import com.edupack.commons.enums.Gender;
import com.edupack.curriculummanagement.Models.CurriculumCategory;
import com.edupack.curriculummanagement.Models.CurriculumClass;
import com.edupack.curriculummanagement.Models.CurriculumCourse;
import com.edupack.curriculummanagement.Models.CurriculumCourseResource;
import com.edupack.curriculummanagement.Models.CurriculumCourseSection;
import com.edupack.curriculummanagement.Models.CurriculumGradingCriteria;
import com.edupack.curriculummanagement.Models.CurriculumOutcome;
import com.edupack.curriculummanagement.Models.CurriculumProgram;
import com.edupack.curriculummanagement.Models.CurriculumRubic;
import com.edupack.curriculummanagement.Models.CurriculumTimetableEntry;
import com.edupack.curriculummanagement.Repositories.CurriculumCategoryRepository;
import com.edupack.curriculummanagement.Repositories.CurriculumClassRepository;
import com.edupack.curriculummanagement.Repositories.CurriculumCourseRepository;
import com.edupack.curriculummanagement.Repositories.CurriculumCourseResourceRepository;
import com.edupack.curriculummanagement.Repositories.CurriculumCoursesSectionRepository;
import com.edupack.curriculummanagement.Repositories.CurriculumGradingCriteriaRepository;
import com.edupack.curriculummanagement.Repositories.CurriculumOutcomeRepository;
import com.edupack.curriculummanagement.Repositories.CurriculumProgramRepository;
import com.edupack.curriculummanagement.Repositories.CurriculumRubicRepository;
import com.edupack.curriculummanagement.Repositories.CurriculumTimetableRepository;
import com.edupack.parameters.campus.Models.Campus;
import com.edupack.parameters.campus.Repositories.CampusRepository;
import com.edupack.student.Models.StudentProgression;
import com.edupack.student.Repositories.StudentProgressRepository;
import com.edupack.workspace.models.LecturerCourseAssignment;
import com.edupack.workspace.models.LecturerProfile;
import com.edupack.workspace.models.StudentCourseEnrollment;
import com.edupack.workspace.repositories.LecturerAssignmentRepository;
import com.edupack.workspace.repositories.LecturerProfileRepository;
import com.edupack.workspace.repositories.StudentEnrollmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Component
@RequiredArgsConstructor
public class AcademicDemoSeeder {

    private static final String[] DOCUMENT_TYPES = {"National ID", "O-Level Certificate", "Proof of Residence"};
    private static final String[] TIMETABLE_DAYS = {"MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY"};

    private final AdmissionStudentRepository studentRepository;
    private final AdmissionProgramRepository admissionProgramRepository;
    private final AdmissionSessionRepository admissionSessionRepository;
    private final AdmissionAcademicYearRepository academicYearRepository;
    private final AdmissionStageRepository admissionStageRepository;
    private final AdmissionStageApproverRepository stageApproverRepository;
    private final AdmissionStageHistoryRepository stageHistoryRepository;
    private final AdmissionApplicantDocumentRepository documentRepository;
    private final AdmissionStudentNextOfKeenRepository nextOfKeenRepository;
    private final AdmissionStudentQualificationRepository qualificationRepository;
    private final AdmissionProgramQuotaRepository quotaRepository;
    private final AdmissionSelectionCriteriaRepository selectionCriteriaRepository;
    private final AdmissionInterviewRepository interviewRepository;
    private final HumanResourceEmployeeRepository employeeRepository;
    private final CurriculumProgramRepository curriculumProgramRepository;
    private final CurriculumCourseRepository curriculumCourseRepository;
    private final CurriculumCategoryRepository curriculumCategoryRepository;
    private final CurriculumOutcomeRepository curriculumOutcomeRepository;
    private final CurriculumGradingCriteriaRepository gradingCriteriaRepository;
    private final CurriculumRubicRepository rubicRepository;
    private final CurriculumClassRepository classRepository;
    private final CurriculumTimetableRepository timetableRepository;
    private final CurriculumCourseResourceRepository courseResourceRepository;
    private final CurriculumCoursesSectionRepository courseSectionRepository;
    private final LecturerProfileRepository lecturerProfileRepository;
    private final LecturerAssignmentRepository lecturerAssignmentRepository;
    private final CampusRepository campusRepository;
    private final StudentProgressRepository studentProgressRepository;
    private final StudentEnrollmentRepository studentEnrollmentRepository;

    public void seed() {
        seedAdmissionsExtras();
        seedCurriculumExtras();
        seedPortals();
        log.info("[demo-seed] Academic extras: admissions docs/NOK/qualifications/history, curriculum classes/resources/timetable, lecturer assignments, student progression");
    }

    private void seedAdmissionsExtras() {
        List<AdmissionStudent> students = studentRepository.findAll();
        List<HumanResourceEmployee> employees = employeeRepository.findAll();
        List<AdmissionStage> stages = new ArrayList<>(admissionStageRepository.findAll());
        stages.sort((a, b) -> Integer.compare(
                a.getPriority() == null ? 0 : a.getPriority(),
                b.getPriority() == null ? 0 : b.getPriority()));
        if (stages.isEmpty()) {
            AdmissionStage created = new AdmissionStage();
            created.setName("Application Review");
            created.setDescription("Initial review");
            created.setPriority(1);
            stages.add(admissionStageRepository.save(created));
        }
        if (stageApproverRepository.count() == 0) {
            for (int i = 0; i < stages.size() && !employees.isEmpty(); i++) {
                AdmissionStageApprover approver = new AdmissionStageApprover();
                approver.setStage(stages.get(i));
                List<HumanResourceEmployee> committee = new ArrayList<>();
                for (int c = 0; c < 3; c++) {
                    int employeeIndex = i * 3 + c;
                    if (employeeIndex < employees.size()) {
                        committee.add(employees.get(employeeIndex));
                    }
                }
                approver.setEmployee(committee);
                stageApproverRepository.save(approver);
            }
        }
        if (selectionCriteriaRepository.count() == 0) {
            AdmissionSelectionCritea merit = new AdmissionSelectionCritea();
            merit.setName("Academic Merit");
            merit.setFormula("Best 5 O-Level subjects with points <= 10");
            merit.setDescription("Applicants are ranked using best five O-Level results and programme-specific subjects.");
            selectionCriteriaRepository.save(merit);
            AdmissionSelectionCritea equity = new AdmissionSelectionCritea();
            equity.setName("Equity Quota");
            equity.setFormula("Reserved seats >= 10% of intake");
            equity.setDescription("Reserved placement for applicants from under-represented districts and special needs.");
            selectionCriteriaRepository.save(equity);
        }

        if (documentRepository.count() == 0) {
            for (AdmissionStudent student : students) {
                for (int d = 0; d < DOCUMENT_TYPES.length; d++) {
                    AdmissionApplicantDocument doc = new AdmissionApplicantDocument();
                    doc.setStudent(student);
                    doc.setDocumentType(DOCUMENT_TYPES[d]);
                    doc.setStatus(student.getIs_active() || d < 2 ? "VERIFIED" : "PENDING");
                    doc.setLink("/seed/docs/applicants/" + student.getApplicationCode() + "-" + (d + 1) + ".pdf");
                    doc.setUploadedDate(LocalDate.now().minusDays(20 - d));
                    documentRepository.save(doc);
                }
            }
        }
        if (nextOfKeenRepository.count() == 0) {
            int i = 0;
            for (AdmissionStudent student : students) {
                AdmissionStudentNextOfKeen nok = new AdmissionStudentNextOfKeen();
                nok.setFullname((i % 2 == 0 ? "Guardian of " : "Parent of ") + student.getFirstname() + " " + student.getLastname());
                nok.setGender(i % 2 == 0 ? Gender.MALE : Gender.FEMALE);
                nok.setRelationship(i % 2 == 0 ? "Father" : "Mother");
                nok.setPhoneNumber("0772" + String.format("%06d", i + 1));
                nok.setStudent(student);
                nextOfKeenRepository.save(nok);
                i++;
            }
        }
        if (qualificationRepository.count() == 0) {
            int i = 0;
            for (AdmissionStudent student : students) {
                AdmissionStudentQualification qualification = new AdmissionStudentQualification();
                qualification.setStudent(student);
                qualification.setCertificate(i % 2 == 0 ? "3 O-Levels + 2 A-Levels" : "5 O-Levels including Mathematics and English");
                qualification.setFile("/seed/docs/qualifications/" + student.getApplicationCode() + "-olevel.pdf");
                qualificationRepository.save(qualification);
                i++;
            }
        }
        if (stageHistoryRepository.count() == 0) {
            int i = 0;
            for (AdmissionStudent student : students) {
                AdmissionStage stage = stages.get(i % stages.size());
                AdmissionStageHistory history = new AdmissionStageHistory();
                history.setStudent(student);
                history.setStage(stage);
                history.setEmployee(employees.isEmpty() ? null : employees.get(i % employees.size()));
                history.setOutcome(i % 5 == 0 ? "REJECTED" : "PASSED");
                history.setComment(i % 5 == 0 ? "Did not meet minimum entry requirements" : "Stage completed successfully");
                stageHistoryRepository.save(history);
                i++;
            }
        }
        if (interviewRepository.count() < students.size()) {
            java.util.Set<Long> interviewedStudentIds = interviewRepository.findAll().stream()
                    .filter(i -> i.getStudent() != null && i.getStudent().getId() != null)
                    .map(i -> i.getStudent().getId())
                    .collect(java.util.stream.Collectors.toSet());
            for (AdmissionStudent student : students) {
                if (student.getId() == null || interviewedStudentIds.contains(student.getId())) {
                    continue;
                }
                String pipeline = student.getPipelineStatus() == null ? "" : student.getPipelineStatus().toUpperCase();
                AdmissionInterview interview = new AdmissionInterview();
                interview.setStudent(student);
                interview.setProgram(student.getProgram());
                String status;
                switch (pipeline) {
                    case "MATRICULATED", "OFFER_GENERATED", "REJECTED", "UNDER_REVIEW" -> status = "COMPLETED";
                    case "INTERVIEW_SCHEDULED" -> status = "SCHEDULED";
                    default -> status = "PENDING";
                }
                interview.setStatus(status);
                LocalDate base = pipeline.equals("INTERVIEW_SCHEDULED")
                        ? LocalDate.now().plusDays(3) : LocalDate.now().minusDays(8);
                interview.setScheduledDate(base.atTime(10, 0));
                interview.setInterviewer("Academic Dean / Admissions Committee");
                interview.setLocation("Admissions Boardroom, Main Campus");
                interviewRepository.save(interview);
            }
        }
        if (quotaRepository.count() == 0) {
            List<AdmissionProgram> admissionPrograms = admissionProgramRepository.findAll();
            List<AdmissionSession> sessions = admissionSessionRepository.findAll();
            if (!sessions.isEmpty()) {
                AdmissionSession session = sessions.get(0);
                for (AdmissionProgram admissionProgram : admissionPrograms) {
                    long admitted = students.stream()
                            .filter(s -> s.getProgram() != null && s.getProgram().getId() != null
                                    && Objects.equals(s.getProgram().getId(), admissionProgram.getId())
                                    && Boolean.TRUE.equals(s.getIs_active()))
                            .count();
                    AdmissionProgramQuota quota = new AdmissionProgramQuota();
                    quota.setProgram(admissionProgram);
                    quota.setSession(session);
                    quota.setTotalSeats(80);
                    quota.setReservedSeats(10);
                    quota.setWaitlistLimit(20);
                    quota.setCurrentAdmittedCount((int) admitted);
                    quotaRepository.save(quota);
                }
            }
        }
    }

    private void seedCurriculumExtras() {
        List<CurriculumProgram> programmes = curriculumProgramRepository.findAll();
        List<CurriculumCourse> courses = curriculumCourseRepository.findAll();
        List<HumanResourceEmployee> employees = employeeRepository.findAll();
        if (curriculumCategoryRepository.count() == 0) {
            String[][] cats = {
                    {"Core", "Compulsory modules for the programme"},
                    {"Elective", "Optional modules selected by students"},
                    {"Practical", "Laboratory, studio and industry attachments"}
            };
            for (String[] c : cats) {
                CurriculumCategory category = new CurriculumCategory();
                category.setCategory(c[0]);
                category.setDescription(c[1]);
                curriculumCategoryRepository.save(category);
            }
        }
        List<CurriculumCategory> categories = curriculumCategoryRepository.findAll();
        CurriculumCategory coreCategory = categories.isEmpty() ? null : categories.get(0);
        if (gradingCriteriaRepository.count() == 0) {
            String[][] criteria = {
                    {"Continuous Assessment", "Tests, assignments and practical work", "30"},
                    {"Final Examination", "End of semester examination", "70"}
            };
            List<CurriculumGradingCriteria> saved = new ArrayList<>();
            for (String[] c : criteria) {
                CurriculumGradingCriteria grading = new CurriculumGradingCriteria();
                grading.setTitle(c[0]);
                grading.setDescription(c[1]);
                grading.setWeight(Integer.parseInt(c[2]));
                saved.add(gradingCriteriaRepository.save(grading));
            }
            if (rubicRepository.count() == 0 && !saved.isEmpty()) {
                String[][] levels = {
                        {"Excellent", "Demonstrates comprehensive mastery with critical insight", "4"},
                        {"Proficient", "Demonstrates solid understanding and application", "3"},
                        {"Developing", "Shows partial understanding with gaps", "2"},
                        {"Not Yet Competent", "Does not meet the required standard", "1"}
                };
                for (CurriculumGradingCriteria grading : saved) {
                    for (String[] l : levels) {
                        CurriculumRubic rubic = new CurriculumRubic();
                        rubic.setTitle(l[0]);
                        rubic.setDescription(l[1]);
                        rubic.setLevel(Integer.parseInt(l[2]));
                        rubic.setGradingCriteria(grading);
                        rubicRepository.save(rubic);
                    }
                }
            }
        }
        CurriculumGradingCriteria mainGrading = gradingCriteriaRepository.findAll().stream().findFirst().orElse(null);
        if (curriculumOutcomeRepository.count() == 0) {
            String[][] outcomes = {
                    {"O1", "Apply disciplinary knowledge to solve real-world problems", "Level 1", "Examination and project"},
                    {"O2", "Communicate effectively in professional contexts", "Level 2", "Presentations and reports"},
                    {"O3", "Work collaboratively in multidisciplinary teams", "Level 2", "Group projects"},
                    {"O4", "Demonstrate ethical and professional conduct", "Level 3", "Portfolio and supervisor report"}
            };
            for (String[] o : outcomes) {
                CurriculumOutcome outcome = new CurriculumOutcome();
                outcome.setTitle(o[0] + " - " + o[1]);
                outcome.setDescription(o[1]);
                outcome.setLevel(o[2]);
                outcome.setAssessmentMethod(o[3]);
                outcome.setCategory(coreCategory);
                outcome.setGrading(mainGrading);
                curriculumOutcomeRepository.save(outcome);
            }
        }
        List<CurriculumOutcome> outcomes = curriculumOutcomeRepository.findAll();
        AcademicContext ctx = resolveAcademicContext();
        if (classRepository.count() == 0) {
            int i = 0;
            for (CurriculumCourse course : courses) {
                if (i >= 16) {
                    break;
                }
                CurriculumClass clazz = new CurriculumClass();
                clazz.setName(course.getCode() + " - Group A");
                clazz.setCourse(course);
                clazz.setAcademicYearId(ctx.academicYearId);
                clazz.setSemesterId(ctx.semesterId);
                HumanResourceEmployee instructor = course.getInstructor() != null ? course.getInstructor()
                        : (employees.isEmpty() ? null : employees.get(i % employees.size()));
                clazz.setInstructorId(instructor == null ? null : instructor.getId());
                clazz.setCapacity(40);
                CurriculumClass saved = classRepository.save(clazz);
                if (timetableRepository.count() == 0) {
                    for (int t = 0; t < 2; t++) {
                        CurriculumTimetableEntry entry = new CurriculumTimetableEntry();
                        entry.setCurriculumClass(saved);
                        entry.setDayOfWeek(TIMETABLE_DAYS[(i + t) % TIMETABLE_DAYS.length]);
                        entry.setStartTime(LocalTime.of(9 + t * 2, 0));
                        entry.setEndTime(LocalTime.of(11 + t * 2, 0));
                        entry.setVenue("Room " + (100 + i) + (t == 0 ? "A" : "B"));
                        timetableRepository.save(entry);
                    }
                }
                i++;
            }
        }
        if (courseResourceRepository.count() == 0) {
            int i = 0;
            for (CurriculumCourse course : courses) {
                if (i >= 12) {
                    break;
                }
                CurriculumCourseResource resource = new CurriculumCourseResource();
                resource.setName(course.getCode() + " Lecture Notes & Reading List");
                resource.setCourseVideoLink("https://media.edupack.local/courses/" + course.getCode().toLowerCase() + "/lecture-1");
                resource.setElibraryLink("/library/catalogue/" + course.getCode().toLowerCase());
                resource.setCurriculumCourse(course);
                courseResourceRepository.save(resource);
                i++;
            }
        }
        if (courseSectionRepository.count() == 0) {
            int i = 0;
            for (CurriculumProgram programme : programmes) {
                CurriculumCourseSection section = new CurriculumCourseSection();
                section.setTitle(programme.getCode() + " - Semester 1 Section");
                section.setCode(programme.getCode() + "-S1");
                section.setCurriculumProgram(programme);
                section.setCurriculumOutcome(outcomes.isEmpty() ? null : outcomes.get(i % outcomes.size()));
                List<HumanResourceEmployee> sectionEmployees = new ArrayList<>();
                if (!employees.isEmpty()) {
                    sectionEmployees.add(employees.get(i % employees.size()));
                }
                section.setEmployee(sectionEmployees);
                courseSectionRepository.save(section);
                i++;
            }
        }
    }

    private void seedPortals() {
        List<HumanResourceEmployee> employees = employeeRepository.findAll();
        List<CurriculumCourse> courses = curriculumCourseRepository.findAll();
        List<Campus> campuses = campusRepository.findAll();
        AcademicContext ctx = resolveAcademicContext();
        if (lecturerProfileRepository.count() == 0) {
            String[] specializations = {"Computer Science", "Accounting & Finance", "Business Management", "Education", "Operations", "Information Systems"};
            for (int i = 0; i < Math.min(employees.size(), 8); i++) {
                HumanResourceEmployee employee = employees.get(i);
                LecturerProfile profile = new LecturerProfile();
                profile.setEmployeeId(employee.getId());
                profile.setStaffNumber(employee.getEcnumber() == null ? "EMP-" + employee.getId() : employee.getEcnumber());
                profile.setQualification(i % 2 == 0 ? "PhD" : "Master's Degree");
                profile.setSpecialization(specializations[i % specializations.length]);
                profile.setOffice("Block A, Office " + (100 + i));
                profile.setPhone(employee.getPhoneNumber());
                profile.setMaxWeeklyHours(20);
                profile.setStatus("ACTIVE");
                lecturerProfileRepository.save(profile);
            }
        }
        if (lecturerAssignmentRepository.count() == 0) {
            List<LecturerProfile> profiles = lecturerProfileRepository.findAll();
            int i = 0;
            for (CurriculumCourse course : courses) {
                Long lecturerId = null;
                if (course.getInstructor() != null) {
                    lecturerId = profiles.stream()
                            .filter(p -> Objects.equals(p.getEmployeeId(), course.getInstructor().getId()))
                            .map(LecturerProfile::getId).findFirst().orElse(null);
                }
                if (lecturerId == null && !profiles.isEmpty()) {
                    lecturerId = profiles.get(i % profiles.size()).getId();
                }
                if (lecturerId == null) {
                    continue;
                }
                LecturerCourseAssignment assignment = new LecturerCourseAssignment();
                assignment.setLecturerId(lecturerId);
                assignment.setCourseId(course.getId());
                assignment.setAcademicYearId(ctx.academicYearId);
                assignment.setSemesterId(ctx.semesterId);
                assignment.setCampusId(campuses.isEmpty() ? null : campuses.get(i % campuses.size()).getId());
                assignment.setRole("LECTURER");
                assignment.setWeeklyHours(4 + (i % 3) * 2);
                assignment.setStatus("ACTIVE");
                lecturerAssignmentRepository.save(assignment);
                i++;
            }
        }
        if (studentProgressRepository.count() == 0) {
            AdmissionAcademicYear academicYear = academicYearRepository.findAll().stream().findFirst().orElse(null);
            for (AdmissionStudent student : studentRepository.findAll()) {
                StudentProgression progression = new StudentProgression();
                if (academicYear != null) {
                    progression.setAcademicYear(academicYear);
                }
                progression.setAcademicStudent(student);
                progression.setDecision(Boolean.TRUE.equals(student.getIs_active()) ? "PROGRESSED" : "PENDING");
                studentProgressRepository.save(progression);
            }
        }
        List<StudentCourseEnrollment> enrollments = studentEnrollmentRepository.findAll();
        if (!enrollments.isEmpty()) {
            String[] grades = {"A", "B+", "B", "C+", "A-", "B-"};
            boolean changed = false;
            for (int i = 0; i < enrollments.size(); i++) {
                StudentCourseEnrollment enrollment = enrollments.get(i);
                if (enrollment.getGrade() == null || enrollment.getGrade().isBlank()) {
                    enrollment.setGrade(grades[i % grades.length]);
                    changed = true;
                }
            }
            if (changed) {
                studentEnrollmentRepository.saveAll(enrollments);
            }
        }
    }

    private AcademicContext resolveAcademicContext() {
        Long academicYearId = academicYearRepository.findAll().stream().map(AdmissionAcademicYear::getId).findFirst().orElse(null);
        Long semesterId = null;
        if (academicYearId != null) {
            semesterId = academicYearRepository.findById(academicYearId)
                    .map(AdmissionAcademicYear::getSemester)
                    .filter(list -> list != null && !list.isEmpty())
                    .map(list -> list.get(0).getId())
                    .orElse(null);
        }
        return new AcademicContext(academicYearId, semesterId);
    }

    private record AcademicContext(Long academicYearId, Long semesterId) {
    }
}
