package com.edupack.seed;

import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.admission.Repositories.AdmissionStudentRepository;
import com.edupack.curriculummanagement.Models.CurriculumCourse;
import com.edupack.curriculummanagement.Repositories.CurriculumCourseRepository;
import com.edupack.workspace.lms.model.LmsAssignment;
import com.edupack.workspace.lms.model.LmsClassroom;
import com.edupack.workspace.lms.model.LmsCourseContent;
import com.edupack.workspace.lms.model.LmsSubmission;
import com.edupack.workspace.lms.repository.LmsAssignmentRepository;
import com.edupack.workspace.lms.repository.LmsClassroomRepository;
import com.edupack.workspace.lms.repository.LmsCourseContentRepository;
import com.edupack.workspace.lms.repository.LmsSubmissionRepository;
import com.edupack.workspace.models.LecturerProfile;
import com.edupack.workspace.repositories.LecturerProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class LmsDemoSeeder {

    private final LmsCourseContentRepository contentRepository;
    private final LmsAssignmentRepository assignmentRepository;
    private final LmsSubmissionRepository submissionRepository;
    private final LmsClassroomRepository classroomRepository;
    private final CurriculumCourseRepository courseRepository;
    private final LecturerProfileRepository lecturerProfileRepository;
    private final AdmissionStudentRepository studentRepository;

    public void seed() {
        List<CurriculumCourse> courses = courseRepository.findAll().stream()
                .filter(c -> !c.isDeleted())
                .sorted((a, b) -> Long.compare(a.getId(), b.getId()))
                .toList();
        if (courses.isEmpty()) {
            return;
        }
        List<LecturerProfile> profiles = lecturerProfileRepository.findAll();
        List<AdmissionStudent> students = studentRepository.findByDeletedIsFalseOrderByIdDesc();
        int createdContents = 0, createdAssignments = 0, createdRooms = 0;

        if (contentRepository.count() == 0) {
            String[][] specs = {
                    {"Lecture 1 - Course Overview & Study Guide", "DOCUMENT", "Course outline, assessment plan and reading list.", "/v1/system-files/course-overview.pdf/lms", null},
                    {"Week 1 Recorded Lecture", "VIDEO", "Recorded lecture covering foundational concepts.", null, "https://media.edupack.local/lms/week-1-lecture"},
                    {"Practical Lab Manual", "SLIDES", "Step-by-step practical exercises for the lab session.", "/v1/system-files/lab-manual.pdf/lms", null},
                    {"Supplementary Reading List", "LINK", "Open-access journals and textbooks for further reading.", null, "https://library.edupack.local/reading-list"},
                    {"Semester Timetable & Assessment Rubric", "DOCUMENT", "Timetable, grading criteria and rubric.", "/v1/system-files/timetable-rubric.pdf/lms", null}
            };
            for (int i = 0; i < Math.min(5, courses.size()); i++) {
                CurriculumCourse course = courses.get(i);
                String[] spec = specs[i];
                LmsCourseContent content = new LmsCourseContent();
                content.setCourseId(course.getId());
                content.setLecturerId(lecturerFor(course, profiles, i));
                content.setTitle(spec[0] + " - " + course.getCode());
                content.setContentType(spec[1]);
                content.setDescription(spec[2]);
                content.setFileUrl(spec[3]);
                content.setExternalUrl(spec[4]);
                content.setPublished(true);
                content.setPublishedDate(LocalDate.now().minusDays(5 - i));
                contentRepository.save(content);
                createdContents++;
            }
        }

        if (assignmentRepository.count() == 0) {
            String[][] specs = {
                    {"Assignment 1 - Individual Essay", "ASSIGNMENT", "80", "Write a 1500-word essay discussing key concepts covered in weeks 1-3. Include references using APA style.", "-2"},
                    {"Quiz 1 - Foundations", "QUIZ", "20", "Short multiple-choice quiz covering the first two lectures.", "5"},
                    {"Test 1 - Mid-Semester Test", "TEST", "50", "Closed-book test covering all topics taught so far. Duration 90 minutes.", "10"},
                    {"Group Project Proposal", "PROJECT", "100", "Submit a 2-page project proposal outlining objectives, methodology and work plan.", "14"},
                    {"Assignment 2 - Case Study Analysis", "ASSIGNMENT", "60", "Analyse the provided case study and recommend practical solutions.", "21"},
                    {"Final Examination", "EXAM", "100", "Comprehensive end-of-semester examination.", "30"}
            };
            for (int i = 0; i < Math.min(specs.length, courses.size() * 2); i++) {
                CurriculumCourse course = courses.get(i % courses.size());
                String[] spec = specs[i];
                LmsAssignment assignment = new LmsAssignment();
                assignment.setCourseId(course.getId());
                assignment.setLecturerId(lecturerFor(course, profiles, i));
                assignment.setTitle(spec[0] + " - " + course.getCode());
                assignment.setDescription(spec[3]);
                assignment.setAssignmentType(spec[1]);
                assignment.setMaxScore(new BigDecimal(spec[2]));
                LocalDateTime due = LocalDateTime.of(LocalDate.now().plusDays(Long.parseLong(spec[4])), LocalTime.of(23, 59));
                assignment.setDueDate(due);
                assignment.setPublished(true);
                assignment.setAcademicYearId(1L);
                assignment.setSemesterId(1L);
                assignmentRepository.save(assignment);
                createdAssignments++;
            }
        }

        if (classroomRepository.count() == 0) {
            for (int i = 0; i < Math.min(4, courses.size()); i++) {
                CurriculumCourse course = courses.get(i);
                LmsClassroom room = new LmsClassroom();
                room.setCourseId(course.getId());
                room.setLecturerId(lecturerFor(course, profiles, i));
                room.setTitle("Virtual Classroom - " + course.getCode());
                room.setDescription("Live online session for " + course.getTitle() + ". Bring questions and completed exercises.");
                room.setPlatform(i % 2 == 0 ? "EDUPACK_MEET" : "ZOOM");
                room.setMeetingLink("https://meet.edupack.local/room/" + course.getCode().toLowerCase() + "-" + (100 + i));
                room.setScheduledStart(LocalDateTime.now().plusDays(1 + i).withHour(10).withMinute(0).withSecond(0).withNano(0));
                room.setScheduledEnd(room.getScheduledStart().plusHours(2));
                room.setStatus("SCHEDULED");
                room.setNotes("Attendance will be recorded.");
                classroomRepository.save(room);
                createdRooms++;
            }
        }

        if (submissionRepository.count() == 0 && !students.isEmpty()) {
            List<LmsAssignment> assignments = assignmentRepository.findByDeletedFalseOrderByIdDesc();
            int studentIndex = 0;
            for (int a = 0; a < assignments.size(); a++) {
                LmsAssignment assignment = assignments.get(a);
                int submitCount = a == 0 ? 4 : (a == 1 ? 3 : 2);
                for (int s = 0; s < submitCount && s < students.size(); s++) {
                    AdmissionStudent student = students.get((a + s) % students.size());
                    LmsSubmission submission = new LmsSubmission();
                    submission.setAssignmentId(assignment.getId());
                    submission.setStudentId(student.getId());
                    submission.setCourseId(assignment.getCourseId());
                    submission.setStudentName(((student.getFirstname() == null ? "" : student.getFirstname()) + " "
                            + (student.getLastname() == null ? "" : student.getLastname())).trim());
                    submission.setContent("Submitted work for " + assignment.getTitle() + " by " + submission.getStudentName() + ".");
                    submission.setFileUrl("/v1/system-files/submission-" + assignment.getId() + "-" + student.getId() + ".pdf/lms");
                    submission.setSubmittedAt(LocalDateTime.now().minusDays(submitCount - s));
                    boolean graded = a < 2 || s == 0;
                    if (graded) {
                        BigDecimal max = assignment.getMaxScore() == null ? new BigDecimal("100") : assignment.getMaxScore();
                        BigDecimal pct = new BigDecimal(new String[]{"0.82", "0.74", "0.91", "0.68", "0.88"}[s % 5]);
                        submission.setScore(max.multiply(pct).setScale(2, java.math.RoundingMode.HALF_UP));
                        submission.setFeedback("Good effort. Improve structure and cite additional sources.");
                        submission.setStatus("GRADED");
                        submission.setGradedAt(LocalDateTime.now().minusDays(1));
                        submission.setGradedBy("lecturer@edupack.local");
                    } else {
                        submission.setStatus("SUBMITTED");
                    }
                    submissionRepository.save(submission);
                    studentIndex++;
                }
            }
        }
        log.info("[demo-seed] LMS: {} content items, {} assignments, {} submissions, {} virtual classrooms",
                contentRepository.count(), assignmentRepository.count(), submissionRepository.count(), classroomRepository.count());
    }

    private Long lecturerFor(CurriculumCourse course, List<LecturerProfile> profiles, int seed) {
        if (course.getInstructor() != null) {
            return course.getInstructor().getId();
        }
        if (!profiles.isEmpty()) {
            return profiles.get(seed % profiles.size()).getEmployeeId();
        }
        return null;
    }
}
