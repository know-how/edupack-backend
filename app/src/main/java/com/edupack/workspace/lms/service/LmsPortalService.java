package com.edupack.workspace.lms.service;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Hr.context.Repositories.HumanResourceEmployeeRepository;
import com.edupack.admission.Models.AdmissionAcademicYear;
import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.admission.Repositories.AdmissionStudentRepository;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.curriculummanagement.Models.CurriculumCourse;
import com.edupack.curriculummanagement.Repositories.CurriculumCourseRepository;
import com.edupack.eventmanagement.model.EventManagementEvent;
import com.edupack.eventmanagement.repository.EventManagementEventRepository;
import com.edupack.usermanager.user.model.User;
import com.edupack.usermanager.user.repository.UserRepository;
import com.edupack.workspace.lms.model.LmsAssignment;
import com.edupack.workspace.lms.model.LmsClassroom;
import com.edupack.workspace.lms.model.LmsCourseContent;
import com.edupack.workspace.lms.model.LmsSubmission;
import com.edupack.workspace.lms.repository.LmsAssignmentRepository;
import com.edupack.workspace.lms.repository.LmsClassroomRepository;
import com.edupack.workspace.lms.repository.LmsCourseContentRepository;
import com.edupack.workspace.lms.repository.LmsSubmissionRepository;
import com.edupack.workspace.models.LecturerCourseAssignment;
import com.edupack.workspace.models.LecturerProfile;
import com.edupack.workspace.models.StudentCourseEnrollment;
import com.edupack.workspace.repositories.LecturerAssignmentRepository;
import com.edupack.workspace.repositories.LecturerProfileRepository;
import com.edupack.workspace.repositories.StudentEnrollmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class LmsPortalService {

    private static final Set<String> ALLOWED_EXT = Set.of("pdf", "doc", "docx", "ppt", "pptx", "xls", "xlsx", "txt", "png", "jpg", "jpeg", "gif", "mp4", "mov", "webm", "zip");

    private final LmsCourseContentRepository contentRepository;
    private final LmsAssignmentRepository assignmentRepository;
    private final LmsSubmissionRepository submissionRepository;
    private final LmsClassroomRepository classroomRepository;
    private final CurriculumCourseRepository courseRepository;
    private final LecturerProfileRepository lecturerProfileRepository;
    private final LecturerAssignmentRepository lecturerAssignmentRepository;
    private final StudentEnrollmentRepository enrollmentRepository;
    private final AdmissionStudentRepository studentRepository;
    private final HumanResourceEmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final EventManagementEventRepository eventRepository;

    @Value("${upload.directory:documents}")
    private String uploadDir;

    // ------------------------------------------------------------------
    // Lecturer portal
    // ------------------------------------------------------------------
    @Transactional(readOnly = true)
    public Map<String, Object> courses(String username) {
        Long lecturerEmployeeId = resolveLecturerEmployeeId(username);
        List<Map<String, Object>> courses = courseRepository.findAll().stream()
                .filter(c -> !c.isDeleted())
                .sorted(Comparator.comparing(c -> c.getCode() == null ? "" : c.getCode()))
                .map(c -> {
                    Map<String, Object> map = courseMap(c);
                    map.put("contentsCount", contentRepository.findByCourseIdAndDeletedFalseOrderByIdDesc(c.getId()).size());
                    map.put("assignmentsCount", assignmentRepository.findByCourseIdAndDeletedFalseOrderByIdDesc(c.getId()).size());
                    map.put("classroomsCount", classroomRepository.findByCourseIdAndDeletedFalseOrderByScheduledStartAsc(c.getId()).size());
                    map.put("lecturer", lecturerName(c));
                    return map;
                }).toList();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("courses", courses);
        result.put("lecturerEmployeeId", lecturerEmployeeId);
        result.put("lecturerProfileId", profileIdForEmployee(lecturerEmployeeId));
        return result;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> contents(Long courseId) {
        List<LmsCourseContent> rows = courseId == null
                ? contentRepository.findByDeletedFalseOrderByIdDesc()
                : contentRepository.findByCourseIdAndDeletedFalseOrderByIdDesc(courseId);
        return rows.stream().map(this::contentMap).toList();
    }

    public Map<String, Object> createContent(Map<String, Object> body, String username) {
        Long courseId = toLong(body.get("courseId"));
        if (courseId == null) throw new InvalidRequestException("courseId is required");
        LmsCourseContent content = new LmsCourseContent();
        applyContent(content, body, username);
        content.setDeleted(false);
        content.setActive(true);
        return contentMap(contentRepository.save(content));
    }

    public Map<String, Object> updateContent(Long id, Map<String, Object> body, String username) {
        LmsCourseContent content = contentRepository.findById(id)
                .filter(c -> !c.isDeleted()).orElseThrow(() -> new RecordNotFoundException("Content not found: " + id));
        applyContent(content, body, username);
        return contentMap(contentRepository.save(content));
    }

    public Map<String, Object> deleteContent(Long id) {
        LmsCourseContent content = contentRepository.findById(id).orElseThrow(() -> new RecordNotFoundException("Content not found: " + id));
        content.setDeleted(true);
        content.setActive(false);
        contentRepository.save(content);
        return Map.of("message", "Content deleted");
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> assignments(Long courseId) {
        List<LmsAssignment> rows = courseId == null
                ? assignmentRepository.findByDeletedFalseOrderByIdDesc()
                : assignmentRepository.findByCourseIdAndDeletedFalseOrderByIdDesc(courseId);
        return rows.stream().map(this::assignmentMap).toList();
    }

    public Map<String, Object> createAssignment(Map<String, Object> body, String username) {
        Long courseId = toLong(body.get("courseId"));
        if (courseId == null) throw new InvalidRequestException("courseId is required");
        String title = str(body.get("title"));
        if (title == null) throw new InvalidRequestException("Assignment title is required");
        LmsAssignment assignment = new LmsAssignment();
        applyAssignment(assignment, body, username);
        assignment.setDeleted(false);
        assignment.setActive(true);
        return assignmentMap(assignmentRepository.save(assignment));
    }

    public Map<String, Object> updateAssignment(Long id, Map<String, Object> body, String username) {
        LmsAssignment assignment = requireAssignment(id);
        applyAssignment(assignment, body, username);
        return assignmentMap(assignmentRepository.save(assignment));
    }

    public Map<String, Object> deleteAssignment(Long id) {
        LmsAssignment assignment = requireAssignment(id);
        assignment.setDeleted(true);
        assignment.setActive(false);
        assignmentRepository.save(assignment);
        return Map.of("message", "Assignment deleted");
    }

    public Map<String, Object> publishAssignment(Long id, boolean published) {
        LmsAssignment assignment = requireAssignment(id);
        assignment.setPublished(published);
        return assignmentMap(assignmentRepository.save(assignment));
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> submissions(Long assignmentId) {
        return submissionRepository.findByAssignmentIdAndDeletedFalseOrderByIdDesc(assignmentId).stream()
                .map(this::submissionMap).toList();
    }

    public Map<String, Object> gradeSubmission(Long id, Map<String, Object> body, String username) {
        LmsSubmission submission = submissionRepository.findById(id)
                .filter(s -> !s.isDeleted()).orElseThrow(() -> new RecordNotFoundException("Submission not found: " + id));
        BigDecimal score = toDecimal(body.get("score"));
        if (score != null) {
            submission.setScore(score);
            submission.setStatus("GRADED");
            submission.setGradedAt(LocalDateTime.now());
            submission.setGradedBy(username == null ? "Lecturer" : username);
        }
        if (body.get("feedback") != null) {
            submission.setFeedback(String.valueOf(body.get("feedback")));
        }
        return submissionMap(submissionRepository.save(submission));
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> classrooms(Long courseId) {
        List<LmsClassroom> rows = courseId == null
                ? classroomRepository.findByDeletedFalseOrderByScheduledStartAsc()
                : classroomRepository.findByCourseIdAndDeletedFalseOrderByScheduledStartAsc(courseId);
        return rows.stream().map(this::classroomMap).toList();
    }

    public Map<String, Object> createClassroom(Map<String, Object> body, String username) {
        Long courseId = toLong(body.get("courseId"));
        if (courseId == null) throw new InvalidRequestException("courseId is required");
        String title = str(body.get("title"));
        if (title == null) throw new InvalidRequestException("Classroom title is required");
        LmsClassroom room = new LmsClassroom();
        applyClassroom(room, body, username);
        room.setDeleted(false);
        room.setActive(true);
        return classroomMap(classroomRepository.save(room));
    }

    public Map<String, Object> updateClassroom(Long id, Map<String, Object> body, String username) {
        LmsClassroom room = classroomRepository.findById(id)
                .filter(r -> !r.isDeleted()).orElseThrow(() -> new RecordNotFoundException("Classroom not found: " + id));
        applyClassroom(room, body, username);
        return classroomMap(classroomRepository.save(room));
    }

    public Map<String, Object> deleteClassroom(Long id) {
        LmsClassroom room = classroomRepository.findById(id).orElseThrow(() -> new RecordNotFoundException("Classroom not found: " + id));
        room.setDeleted(true);
        room.setActive(false);
        classroomRepository.save(room);
        return Map.of("message", "Classroom deleted");
    }

    @Transactional(readOnly = true)
    public Map<String, Object> lecturerReports(String username) {
        List<LmsAssignment> assignments = assignmentRepository.findByDeletedFalseOrderByIdDesc();
        List<LmsSubmission> submissions = submissionRepository.findByDeletedFalseOrderByIdDesc().stream()
                .filter(s -> !s.isDeleted()).toList();
        List<LmsClassroom> rooms = classroomRepository.findByDeletedFalseOrderByScheduledStartAsc();
        Map<Long, CurriculumCourse> courses = courseRepository.findAll().stream()
                .collect(Collectors.toMap(CurriculumCourse::getId, c -> c, (a, b) -> a));
        Map<Long, List<LmsAssignment>> assignmentsByCourse = assignments.stream()
                .filter(a -> a.getCourseId() != null)
                .collect(Collectors.groupingBy(LmsAssignment::getCourseId));
        List<Map<String, Object>> perCourse = new ArrayList<>();
        for (Map.Entry<Long, List<LmsAssignment>> entry : assignmentsByCourse.entrySet()) {
            CurriculumCourse course = courses.get(entry.getKey());
            if (course == null) continue;
            Set<Long> ids = entry.getValue().stream().map(LmsAssignment::getId).collect(Collectors.toSet());
            List<LmsSubmission> courseSubs = submissions.stream().filter(s -> ids.contains(s.getAssignmentId())).toList();
            List<BigDecimal> scores = courseSubs.stream().map(LmsSubmission::getScore).filter(Objects::nonNull).toList();
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("courseId", course.getId());
            row.put("courseCode", course.getCode());
            row.put("courseTitle", course.getTitle());
            row.put("assignments", entry.getValue().size());
            row.put("published", entry.getValue().stream().filter(a -> Boolean.TRUE.equals(a.getPublished())).count());
            row.put("submissions", courseSubs.size());
            row.put("graded", courseSubs.stream().filter(s -> "GRADED".equalsIgnoreCase(s.getStatus())).count());
            row.put("averageScore", scores.isEmpty() ? null : scores.stream().reduce(BigDecimal.ZERO, BigDecimal::add)
                    .divide(BigDecimal.valueOf(scores.size()), 2, RoundingMode.HALF_UP));
            perCourse.add(row);
        }
        List<Map<String, Object>> courseHistory = courseRepository.findAll().stream()
                .filter(c -> !c.isDeleted()).map(c -> {
                    Map<String, Object> map = courseMap(c);
                    map.put("lecturer", lecturerName(c));
                    map.put("contentsCount", contentRepository.findByCourseIdAndDeletedFalseOrderByIdDesc(c.getId()).size());
                    return map;
                }).toList();
        List<Map<String, Object>> events = eventRepository.findByDeletedFalseOrderByStartDateTimeAsc().stream()
                .limit(10).map(e -> {
                    Map<String, Object> map = new LinkedHashMap<>();
                    map.put("id", e.getId());
                    map.put("title", e.getTitle());
                    map.put("eventType", e.getEventType());
                    map.put("startDateTime", e.getStartDateTime());
                    map.put("venue", e.getVenue());
                    map.put("status", e.getStatus());
                    return map;
                }).toList();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalCourses", courseHistory.size());
        result.put("totalAssignments", assignments.size());
        result.put("publishedAssignments", assignments.stream().filter(a -> Boolean.TRUE.equals(a.getPublished())).count());
        result.put("totalSubmissions", submissions.size());
        List<BigDecimal> allScores = submissions.stream().map(LmsSubmission::getScore).filter(Objects::nonNull).toList();
        result.put("gradedSubmissions", submissions.stream().filter(s -> "GRADED".equalsIgnoreCase(s.getStatus())).count());
        result.put("averageScore", allScores.isEmpty() ? null : allScores.stream().reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(allScores.size()), 2, RoundingMode.HALF_UP));
        result.put("pendingGrading", submissions.stream().filter(s -> !"GRADED".equalsIgnoreCase(s.getStatus())).count());
        result.put("classrooms", rooms.size());
        result.put("perCourse", perCourse);
        result.put("courses", courseHistory);
        result.put("events", events);
        return result;
    }

    public Map<String, Object> upload(MultipartFile file) {
        if (file == null || file.isEmpty()) throw new InvalidRequestException("File is required");
        String original = file.getOriginalFilename() == null ? "file" : file.getOriginalFilename();
        String ext = original.contains(".") ? original.substring(original.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT) : "";
        if (!ALLOWED_EXT.contains(ext)) throw new InvalidRequestException("Unsupported file type: " + ext);
        try {
            Path dir = Paths.get(uploadDir, "lms").toAbsolutePath().normalize();
            Files.createDirectories(dir);
            String stored = UUID.randomUUID() + "." + ext;
            Path target = dir.resolve(stored).normalize();
            if (!target.startsWith(dir)) throw new InvalidRequestException("Invalid file path");
            file.transferTo(target.toFile());
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("fileName", original);
            result.put("storedName", stored);
            result.put("url", "/v1/system-files/" + stored + "/lms");
            result.put("size", file.getSize());
            result.put("extension", ext);
            return result;
        } catch (IOException ex) {
            throw new InvalidRequestException("Could not store file: " + ex.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // Student portal
    // ------------------------------------------------------------------
    @Transactional(readOnly = true)
    public Map<String, Object> studentModules(String username, Long explicitStudentId) {
        AdmissionStudent student = resolveStudent(username, explicitStudentId);
        Long studentId = student.getId();
        List<StudentCourseEnrollment> enrollments = enrollmentRepository.findByStudentIdAndDeletedFalseOrderByIdDesc(studentId);
        Map<Long, StudentCourseEnrollment> enrollmentByCourse = enrollments.stream()
                .filter(e -> e.getCourseId() != null)
                .collect(Collectors.toMap(StudentCourseEnrollment::getCourseId, e -> e, (a, b) -> a));
        Long programId = student.getProgram() != null && student.getProgram().getProgram() != null
                ? student.getProgram().getProgram().getId() : null;
        List<CurriculumCourse> courses = programId != null
                ? courseRepository.findAllByCurriculumProgram_IdAndDeletedIsFalseOrderByCodeAsc(programId)
                : courseRepository.findAll().stream().filter(c -> !c.isDeleted()).toList();
        List<Map<String, Object>> modules = courses.stream().map(course -> {
            Map<String, Object> map = courseMap(course);
            StudentCourseEnrollment enrollment = enrollmentByCourse.get(course.getId());
            map.put("enrolled", enrollment != null);
            map.put("grade", enrollment == null ? null : enrollment.getGrade());
            map.put("credits", enrollment == null ? 0 : enrollment.getCredits());
            map.put("enrollmentStatus", enrollment == null ? null : enrollment.getStatus());
            map.put("lecturer", lecturerName(course));
            map.put("contents", contentRepository.findByCourseIdAndDeletedFalseOrderByIdDesc(course.getId()).stream()
                    .filter(c -> Boolean.TRUE.equals(c.getPublished())).map(this::contentMap).toList());
            map.put("classrooms", classroomRepository.findByCourseIdAndDeletedFalseOrderByScheduledStartAsc(course.getId()).stream()
                    .map(this::classroomMap).toList());
            return map;
        }).toList();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("studentId", studentId);
        result.put("studentName", ((student.getFirstname() == null ? "" : student.getFirstname()) + " "
                + (student.getLastname() == null ? "" : student.getLastname())).trim());
        result.put("studentNumber", student.getStudentNumber());
        result.put("programme", programId == null ? (student.getProgram() == null ? null
                : student.getProgram().getProgram().getName()) : courses.isEmpty() ? null : student.getProgram().getProgram().getName());
        result.put("modules", modules);
        return result;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> studentAssignments(String username, Long explicitStudentId) {
        AdmissionStudent student = resolveStudent(username, explicitStudentId);
        List<StudentCourseEnrollment> enrollments = enrollmentRepository.findByStudentIdAndDeletedFalseOrderByIdDesc(student.getId());
        Set<Long> courseIds = enrollments.stream().map(StudentCourseEnrollment::getCourseId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, CurriculumCourse> courses = courseRepository.findAll().stream()
                .collect(Collectors.toMap(CurriculumCourse::getId, c -> c, (a, b) -> a));
        List<Map<String, Object>> list = new ArrayList<>();
        for (Long courseId : courseIds) {
            for (LmsAssignment assignment : assignmentRepository
                    .findByCourseIdAndPublishedTrueAndDeletedFalseOrderByDueDateAsc(courseId)) {
                Map<String, Object> map = assignmentMap(assignment);
                CurriculumCourse course = courses.get(courseId);
                map.put("courseCode", course == null ? null : course.getCode());
                map.put("courseTitle", course == null ? null : course.getTitle());
                LmsSubmission submission = submissionRepository
                        .findByAssignmentIdAndStudentIdAndDeletedFalse(assignment.getId(), student.getId()).orElse(null);
                map.put("submission", submission == null ? null : submissionMap(submission));
                list.add(map);
            }
        }
        list.sort(Comparator.comparing(m -> String.valueOf(m.getOrDefault("dueDate", ""))));
        return list;
    }

    public Map<String, Object> submitAssignment(String username, Map<String, Object> body, Long explicitStudentId) {
        AdmissionStudent student = resolveStudent(username, explicitStudentId);
        Long assignmentId = toLong(body.get("assignmentId"));
        if (assignmentId == null) throw new InvalidRequestException("assignmentId is required");
        LmsAssignment assignment = requireAssignment(assignmentId);
        if (!Boolean.TRUE.equals(assignment.getPublished())) {
            throw new InvalidRequestException("This assignment is not open for submissions yet");
        }
        LmsSubmission submission = submissionRepository
                .findByAssignmentIdAndStudentIdAndDeletedFalse(assignmentId, student.getId())
                .orElseGet(LmsSubmission::new);
        submission.setAssignmentId(assignmentId);
        submission.setStudentId(student.getId());
        submission.setCourseId(assignment.getCourseId());
        submission.setStudentName(((student.getFirstname() == null ? "" : student.getFirstname()) + " "
                + (student.getLastname() == null ? "" : student.getLastname())).trim());
        if (body.get("content") != null) submission.setContent(String.valueOf(body.get("content")));
        if (body.get("fileUrl") != null) submission.setFileUrl(String.valueOf(body.get("fileUrl")));
        submission.setSubmittedAt(LocalDateTime.now());
        submission.setStatus(assignment.getDueDate() != null && LocalDateTime.now().isAfter(assignment.getDueDate())
                ? "LATE" : "SUBMITTED");
        submission.setDeleted(false);
        submission.setActive(true);
        return submissionMap(submissionRepository.save(submission));
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> studentClassrooms(String username, Long explicitStudentId) {
        AdmissionStudent student = resolveStudent(username, explicitStudentId);
        Set<Long> courseIds = enrollmentRepository.findByStudentIdAndDeletedFalseOrderByIdDesc(student.getId()).stream()
                .map(StudentCourseEnrollment::getCourseId).filter(Objects::nonNull).collect(Collectors.toSet());
        List<Map<String, Object>> result = new ArrayList<>();
        for (Long courseId : courseIds) {
            for (LmsClassroom room : classroomRepository.findByCourseIdAndDeletedFalseOrderByScheduledStartAsc(courseId)) {
                Map<String, Object> map = classroomMap(room);
                result.add(map);
            }
        }
        result.sort(Comparator.comparing(m -> String.valueOf(m.getOrDefault("scheduledStart", ""))));
        return result;
    }

    public Map<String, Object> studentProfile(String username, Long explicitStudentId) {
        AdmissionStudent student = resolveStudent(username, explicitStudentId);
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", student.getId());
        map.put("name", ((student.getFirstname() == null ? "" : student.getFirstname()) + " "
                + (student.getLastname() == null ? "" : student.getLastname())).trim());
        map.put("studentNumber", student.getStudentNumber());
        map.put("email", student.getEmail());
        map.put("campusId", null);
        return map;
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------
    private void applyContent(LmsCourseContent content, Map<String, Object> body, String username) {
        if (body.get("courseId") != null) content.setCourseId(toLong(body.get("courseId")));
        String title = str(body.get("title"));
        if (title != null) content.setTitle(title);
        if (content.getTitle() == null) throw new InvalidRequestException("Content title is required");
        content.setLecturerId(toLong(body.get("lecturerId")) != null ? toLong(body.get("lecturerId")) : resolveLecturerEmployeeId(username));
        content.setContentType(normalize(str(body.get("contentType")), List.of("DOCUMENT", "VIDEO", "IMAGE", "LINK", "SLIDES", "AUDIO"), "DOCUMENT"));
        content.setDescription(str(body.get("description")));
        content.setFileUrl(str(body.get("fileUrl")));
        content.setExternalUrl(str(body.get("externalUrl")));
        content.setPublished(body.get("published") == null || toBoolean(body.get("published")));
        content.setPublishedDate(LocalDate.now());
    }

    private void applyAssignment(LmsAssignment assignment, Map<String, Object> body, String username) {
        if (body.get("courseId") != null) assignment.setCourseId(toLong(body.get("courseId")));
        String title = str(body.get("title"));
        if (title != null) assignment.setTitle(title);
        if (assignment.getTitle() == null) throw new InvalidRequestException("Assignment title is required");
        assignment.setLecturerId(toLong(body.get("lecturerId")) != null ? toLong(body.get("lecturerId")) : resolveLecturerEmployeeId(username));
        assignment.setDescription(str(body.get("description")));
        assignment.setAssignmentType(normalize(str(body.get("assignmentType")), List.of("ASSIGNMENT", "QUIZ", "TEST", "EXAM", "PROJECT"), "ASSIGNMENT"));
        BigDecimal max = toDecimal(body.get("maxScore"));
        assignment.setMaxScore(max == null ? new BigDecimal("100") : max);
        assignment.setDueDate(parseDateTime(body.get("dueDate")));
        assignment.setPublished(toBoolean(body.get("published")));
        assignment.setAttachmentUrl(str(body.get("attachmentUrl")));
        assignment.setAcademicYearId(toLong(body.get("academicYearId")));
        assignment.setSemesterId(toLong(body.get("semesterId")));
    }

    private void applyClassroom(LmsClassroom room, Map<String, Object> body, String username) {
        if (body.get("courseId") != null) room.setCourseId(toLong(body.get("courseId")));
        String title = str(body.get("title"));
        if (title != null) room.setTitle(title);
        if (room.getTitle() == null) throw new InvalidRequestException("Classroom title is required");
        room.setLecturerId(toLong(body.get("lecturerId")) != null ? toLong(body.get("lecturerId")) : resolveLecturerEmployeeId(username));
        room.setDescription(str(body.get("description")));
        room.setPlatform(normalize(str(body.get("platform")), List.of("EDUPACK_MEET", "ZOOM", "TEAMS", "GOOGLE_MEET", "OTHER"), "EDUPACK_MEET"));
        room.setMeetingLink(str(body.get("meetingLink")));
        room.setScheduledStart(parseDateTime(body.get("scheduledStart")));
        room.setScheduledEnd(parseDateTime(body.get("scheduledEnd")));
        room.setStatus(normalize(str(body.get("status")), List.of("SCHEDULED", "LIVE", "ENDED", "CANCELLED"), "SCHEDULED"));
        room.setRecordingUrl(str(body.get("recordingUrl")));
        room.setNotes(str(body.get("notes")));
    }

    private LmsAssignment requireAssignment(Long id) {
        return assignmentRepository.findById(id).filter(a -> !a.isDeleted())
                .orElseThrow(() -> new RecordNotFoundException("Assignment not found: " + id));
    }

    private Map<String, Object> courseMap(CurriculumCourse c) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", c.getId());
        map.put("code", c.getCode());
        map.put("title", c.getTitle());
        map.put("description", c.getDescription());
        map.put("syllabus", c.getSyllabus());
        map.put("programme", c.getCurriculumProgram() == null ? null : c.getCurriculumProgram().getName());
        map.put("programmeId", c.getCurriculumProgram() == null ? null : c.getCurriculumProgram().getId());
        map.put("instructorId", c.getInstructor() == null ? null : c.getInstructor().getId());
        map.put("lecturer", lecturerName(c));
        return map;
    }

    private String lecturerName(CurriculumCourse course) {
        if (course.getInstructor() == null) return null;
        HumanResourceEmployee e = course.getInstructor();
        return ((e.getFirstname() == null ? "" : e.getFirstname()) + " " + (e.getLastname() == null ? "" : e.getLastname())).trim();
    }

    private Map<String, Object> contentMap(LmsCourseContent c) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", c.getId());
        map.put("courseId", c.getCourseId());
        map.put("courseCode", courseRepository.findById(c.getCourseId()).map(CurriculumCourse::getCode).orElse(null));
        map.put("lecturerId", c.getLecturerId());
        map.put("title", c.getTitle());
        map.put("contentType", c.getContentType());
        map.put("description", c.getDescription());
        map.put("fileUrl", c.getFileUrl());
        map.put("externalUrl", c.getExternalUrl());
        map.put("published", Boolean.TRUE.equals(c.getPublished()));
        map.put("publishedDate", c.getPublishedDate());
        return map;
    }

    private Map<String, Object> assignmentMap(LmsAssignment a) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", a.getId());
        map.put("courseId", a.getCourseId());
        map.put("courseCode", courseRepository.findById(a.getCourseId()).map(CurriculumCourse::getCode).orElse(null));
        map.put("courseTitle", courseRepository.findById(a.getCourseId()).map(CurriculumCourse::getTitle).orElse(null));
        map.put("lecturerId", a.getLecturerId());
        map.put("title", a.getTitle());
        map.put("description", a.getDescription());
        map.put("assignmentType", a.getAssignmentType());
        map.put("maxScore", a.getMaxScore());
        map.put("dueDate", a.getDueDate());
        map.put("published", Boolean.TRUE.equals(a.getPublished()));
        map.put("attachmentUrl", a.getAttachmentUrl());
        map.put("academicYearId", a.getAcademicYearId());
        map.put("semesterId", a.getSemesterId());
        map.put("submissionsCount", submissionRepository.findByAssignmentIdAndDeletedFalseOrderByIdDesc(a.getId()).size());
        map.put("gradedCount", submissionRepository.findByAssignmentIdAndDeletedFalseOrderByIdDesc(a.getId()).stream()
                .filter(s -> "GRADED".equalsIgnoreCase(s.getStatus())).count());
        return map;
    }

    private Map<String, Object> submissionMap(LmsSubmission s) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", s.getId());
        map.put("assignmentId", s.getAssignmentId());
        map.put("studentId", s.getStudentId());
        map.put("courseId", s.getCourseId());
        map.put("studentName", s.getStudentName());
        map.put("content", s.getContent());
        map.put("fileUrl", s.getFileUrl());
        map.put("submittedAt", s.getSubmittedAt());
        map.put("status", s.getStatus());
        map.put("score", s.getScore());
        map.put("feedback", s.getFeedback());
        map.put("gradedAt", s.getGradedAt());
        map.put("gradedBy", s.getGradedBy());
        return map;
    }

    private Map<String, Object> classroomMap(LmsClassroom r) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", r.getId());
        map.put("courseId", r.getCourseId());
        map.put("courseCode", courseRepository.findById(r.getCourseId()).map(CurriculumCourse::getCode).orElse(null));
        map.put("courseTitle", courseRepository.findById(r.getCourseId()).map(CurriculumCourse::getTitle).orElse(null));
        map.put("lecturerId", r.getLecturerId());
        map.put("title", r.getTitle());
        map.put("description", r.getDescription());
        map.put("platform", r.getPlatform());
        map.put("meetingLink", r.getMeetingLink());
        map.put("scheduledStart", r.getScheduledStart());
        map.put("scheduledEnd", r.getScheduledEnd());
        map.put("status", r.getStatus());
        map.put("recordingUrl", r.getRecordingUrl());
        map.put("notes", r.getNotes());
        return map;
    }

    private Long resolveLecturerEmployeeId(String username) {
        if (username == null || username.isBlank()) return null;
        return userRepository.findByUsername(username).map(User::getSourceId).orElseGet(() ->
                employeeRepository.findAll().stream().filter(e -> username.equalsIgnoreCase(e.getEmail()))
                        .map(HumanResourceEmployee::getId).findFirst().orElse(null));
    }

    private Long profileIdForEmployee(Long employeeId) {
        if (employeeId == null) return null;
        return lecturerProfileRepository.findAll().stream().filter(p -> Objects.equals(p.getEmployeeId(), employeeId))
                .map(LecturerProfile::getId).findFirst().orElse(null);
    }

    private AdmissionStudent resolveStudent(String username, Long explicitStudentId) {
        if (explicitStudentId != null) {
            return studentRepository.findById(explicitStudentId)
                    .orElseThrow(() -> new RecordNotFoundException("Student not found: " + explicitStudentId));
        }
        if (username != null && !username.isBlank()) {
            User user = userRepository.findByUsername(username).orElse(null);
            if (user != null && user.getSourceId() != null) {
                AdmissionStudent bySource = studentRepository.findById(user.getSourceId()).orElse(null);
                if (bySource != null) return bySource;
            }
            AdmissionStudent byLogin = studentRepository.findByLogin(username).orElse(null);
            if (byLogin != null) return byLogin;
        }
        for (StudentCourseEnrollment enrollment : enrollmentRepository.findByDeletedFalseOrderByIdDesc()) {
            if (enrollment.getStudentId() != null) {
                AdmissionStudent enrolled = studentRepository.findById(enrollment.getStudentId()).orElse(null);
                if (enrolled != null) {
                    return enrolled;
                }
            }
        }
        return studentRepository.findByDeletedIsFalseOrderByIdDesc().stream().findFirst()
                .orElseThrow(() -> new RecordNotFoundException("No student record found"));
    }

    private String normalize(String value, List<String> allowed, String fallback) {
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

    private Long toLong(Object o) {
        if (o == null || String.valueOf(o).isBlank()) return null;
        try { return Long.parseLong(String.valueOf(o).trim()); } catch (NumberFormatException ex) { return null; }
    }

    private BigDecimal toDecimal(Object o) {
        if (o == null || String.valueOf(o).isBlank()) return null;
        try { return new BigDecimal(String.valueOf(o).trim()); } catch (NumberFormatException ex) { return null; }
    }

    private LocalDateTime parseDateTime(Object o) {
        String s = str(o);
        if (s == null) return null;
        try {
            return LocalDateTime.parse(s.replace(' ', 'T'));
        } catch (Exception ex) {
            try {
                return LocalDate.parse(s.substring(0, Math.min(10, s.length()))).atTime(23, 59);
            } catch (Exception ignored) {
                return null;
            }
        }
    }
}
