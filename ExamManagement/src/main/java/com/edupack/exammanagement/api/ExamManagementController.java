package com.edupack.exammanagement.api;

import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.admission.Repositories.AdmissionStudentRepository;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.curriculummanagement.Models.CurriculumCourse;
import com.edupack.curriculummanagement.Repositories.CurriculumCourseRepository;
import com.edupack.exammanagement.Models.ExamManagementExam;
import com.edupack.exammanagement.Models.enums.ExamStatus;
import com.edupack.exammanagement.Models.enums.ExamType;
import com.edupack.exammanagement.Repositories.ExamManagementExamAttemptRepository;
import com.edupack.exammanagement.Repositories.ExamManagementExamRepository;
import com.edupack.exammanagement.Repositories.ExamManagementQuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/exam/exams")
@RequiredArgsConstructor
public class ExamManagementController {

    private final ExamManagementExamRepository examRepository;
    private final ExamManagementQuestionRepository questionRepository;
    private final ExamManagementExamAttemptRepository attemptRepository;
    private final CurriculumCourseRepository courseRepository;
    private final AdmissionStudentRepository studentRepository;

    @GetMapping("/all")
    @Transactional(readOnly = true)
    public List<Map<String, Object>> all() {
        return examRepository.findAll().stream().filter(e -> !e.isDeleted())
                .sorted((a, b) -> Long.compare(a.getId(), b.getId()))
                .map(this::map).toList();
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<Map<String, Object>> allAlias() {
        return all();
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public Map<String, Object> get(@PathVariable Long id) {
        return map(require(id));
    }

    @PostMapping
    @Transactional
    public Map<String, Object> create(@RequestBody Map<String, Object> body) {
        ExamManagementExam exam = new ExamManagementExam();
        apply(exam, body);
        exam.setDeleted(false);
        exam.setActive(true);
        return map(examRepository.save(exam));
    }

    @PutMapping("/{id}")
    @Transactional
    public Map<String, Object> update(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        ExamManagementExam exam = require(id);
        apply(exam, body);
        return map(examRepository.save(exam));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public Map<String, Object> delete(@PathVariable Long id) {
        ExamManagementExam exam = require(id);
        exam.setDeleted(true);
        exam.setActive(false);
        examRepository.save(exam);
        return Map.of("message", "Exam deleted");
    }

    @GetMapping("/{id}/attempts")
    @Transactional(readOnly = true)
    public List<Map<String, Object>> attempts(@PathVariable Long id) {
        List<Map<String, Object>> rows = new ArrayList<>();
        for (var attempt : attemptRepository.findAll()) {
            if (attempt.getExam() != null && id.equals(attempt.getExam().getId())) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("id", attempt.getId());
                row.put("examId", id);
                row.put("studentId", attempt.getStudent() == null ? null : attempt.getStudent().getId());
                row.put("studentName", attempt.getStudent() == null ? null
                        : ((attempt.getStudent().getFirstname() == null ? "" : attempt.getStudent().getFirstname()) + " "
                        + (attempt.getStudent().getLastname() == null ? "" : attempt.getStudent().getLastname())).trim());
                row.put("score", attempt.getScore());
                row.put("attemptNumber", attempt.getAttemptNumber());
                row.put("status", attempt.getStatus() == null ? null : attempt.getStatus().name());
                row.put("startTime", attempt.getStartTime());
                row.put("endTime", attempt.getEndTime());
                rows.add(row);
            }
        }
        return rows;
    }

    private void apply(ExamManagementExam exam, Map<String, Object> body) {
        if (body == null) throw new InvalidRequestException("Exam payload is required");
        if (body.get("title") != null) exam.setTitle(String.valueOf(body.get("title")).trim());
        if (exam.getTitle() == null || exam.getTitle().isBlank()) throw new InvalidRequestException("Exam title is required");
        if (body.get("description") != null) exam.setDescription(String.valueOf(body.get("description")));
        if (body.get("startTime") != null) exam.setStartTime(parse(body.get("startTime")));
        if (body.get("endTime") != null) exam.setEndTime(parse(body.get("endTime")));
        if (body.get("durationMinutes") != null) exam.setDurationMinutes(toInt(body.get("durationMinutes")));
        if (body.get("totalMarks") != null) exam.setTotalMarks(toInt(body.get("totalMarks")));
        if (body.get("courseId") != null) {
            Long courseId = toLong(body.get("courseId"));
            CurriculumCourse course = courseRepository.findById(courseId)
                    .orElseThrow(() -> new InvalidRequestException("Course not found: " + courseId));
            exam.setCourse(course);
        }
        if (body.get("status") != null) {
            try { exam.setStatus(ExamStatus.valueOf(String.valueOf(body.get("status")).toUpperCase(Locale.ROOT))); }
            catch (Exception ex) { exam.setStatus(ExamStatus.SCHEDULED); }
        } else if (exam.getStatus() == null) {
            exam.setStatus(ExamStatus.SCHEDULED);
        }
        if (body.get("examType") != null) {
            String raw = String.valueOf(body.get("examType")).toUpperCase(Locale.ROOT);
            if ("FINAL".equals(raw)) raw = "MULTIPLE_CHOICE";
            if ("INCLASS".equals(raw) || "MOCK".equals(raw) || "CANCELLED".equals(raw)) raw = "SHORT_ANSWER";
            try { exam.setExamType(ExamType.valueOf(raw)); } catch (Exception ex) { exam.setExamType(ExamType.MULTIPLE_CHOICE); }
        } else if (exam.getExamType() == null) {
            exam.setExamType(ExamType.MULTIPLE_CHOICE);
        }
        if (body.get("documentUrl") != null) exam.setDocumentUrl(String.valueOf(body.get("documentUrl")));
    }

    private Map<String, Object> map(ExamManagementExam e) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", e.getId());
        map.put("title", e.getTitle());
        map.put("description", e.getDescription());
        map.put("startTime", e.getStartTime());
        map.put("endTime", e.getEndTime());
        map.put("durationMinutes", e.getDurationMinutes());
        map.put("totalMarks", e.getTotalMarks());
        map.put("courseId", e.getCourse() == null ? null : e.getCourse().getId());
        map.put("courseCode", e.getCourse() == null ? null : e.getCourse().getCode());
        map.put("courseTitle", e.getCourse() == null ? null : e.getCourse().getTitle());
        map.put("status", e.getStatus() == null ? null : e.getStatus().name());
        map.put("examType", e.getExamType() == null ? null : e.getExamType().name());
        map.put("documentUrl", e.getDocumentUrl());
        map.put("active", e.isActive());
        map.put("questionsCount", questionRepository.findAll().stream()
                .filter(q -> q.getExam() != null && e.getId() != null && e.getId().equals(q.getExam().getId())).count());
        return map;
    }

    private ExamManagementExam require(Long id) {
        return examRepository.findById(id).filter(e -> !e.isDeleted())
                .orElseThrow(() -> new RecordNotFoundException("Exam not found: " + id));
    }

    private LocalDateTime parse(Object o) {
        try { return LocalDateTime.parse(String.valueOf(o).replace(' ', 'T')); }
        catch (Exception ex) { return null; }
    }

    private Integer toInt(Object o) {
        try { return (int) Math.round(Double.parseDouble(String.valueOf(o))); } catch (Exception ex) { return null; }
    }

    private Long toLong(Object o) {
        try { return Long.parseLong(String.valueOf(o).trim()); } catch (Exception ex) { return null; }
    }
}
