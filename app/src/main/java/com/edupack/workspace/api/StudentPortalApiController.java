package com.edupack.workspace.api;

import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.admission.Repositories.AdmissionStudentRepository;
import com.edupack.workspace.models.StudentCourseEnrollment;
import com.edupack.workspace.repositories.StudentEnrollmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/v1/student-portal")
@RequiredArgsConstructor
public class StudentPortalApiController {

    private final StudentEnrollmentRepository enrollmentRepository;
    private final AdmissionStudentRepository studentRepository;

    @GetMapping("/students")
    public List<Map<String, Object>> students() {
        return studentRepository.findByDeletedIsFalseOrderByIdDesc().stream()
                .map(student -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("id", student.getId());
                    item.put("name", fullName(student));
                    item.put("studentNumber", student.getStudentNumber());
                    item.put("status", student.getApplicationStatus());
                    return item;
                })
                .collect(Collectors.toList());
    }

    @GetMapping("/enrollments")
    public List<StudentCourseEnrollment> enrollments(@RequestParam(required = false) Long studentId) {
        return studentId == null
                ? enrollmentRepository.findByDeletedFalseOrderByIdDesc()
                : enrollmentRepository.findByStudentIdAndDeletedFalseOrderByIdDesc(studentId);
    }

    @PostMapping("/enrollments")
    @Transactional
    public StudentCourseEnrollment createEnrollment(@RequestBody StudentCourseEnrollment input) {
        validateEnrollment(input);
        input.setId(null);
        input.setActive(true);
        input.setDeleted(false);
        if (input.getEnrolledDate() == null) input.setEnrolledDate(LocalDate.now());
        return enrollmentRepository.save(input);
    }

    @PutMapping("/enrollments/{id}")
    @Transactional
    public StudentCourseEnrollment updateEnrollment(@PathVariable Long id,
                                                    @RequestBody StudentCourseEnrollment input) {
        StudentCourseEnrollment existing = enrollmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Enrollment not found"));
        validateEnrollment(input);
        input.setId(existing.getId());
        input.setDeleted(existing.isDeleted());
        return enrollmentRepository.save(input);
    }

    @DeleteMapping("/enrollments/{id}")
    @Transactional
    public void deleteEnrollment(@PathVariable Long id) {
        StudentCourseEnrollment existing = enrollmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Enrollment not found"));
        existing.setDeleted(true);
        existing.setActive(false);
        enrollmentRepository.save(existing);
    }

    @GetMapping("/me")
    public Map<String, Object> me(Principal principal) {
        Map<String, Object> payload = new LinkedHashMap<>();
        if (principal == null) return payload;
        AdmissionStudent student = studentRepository.findByLogin(principal.getName()).orElse(null);
        if (student == null) return payload;
        payload.put("student", student);
        payload.put("enrollments", enrollmentRepository
                .findByStudentIdAndDeletedFalseOrderByIdDesc(student.getId()));
        return payload;
    }

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard() {
        List<StudentCourseEnrollment> enrollments = enrollmentRepository.findByDeletedFalseOrderByIdDesc();
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("totalEnrollments", enrollments.size());
        payload.put("activeEnrollments", enrollments.stream()
                .filter(enrollment -> "ENROLLED".equalsIgnoreCase(enrollment.getStatus()))
                .count());
        payload.put("completedEnrollments", enrollments.stream()
                .filter(enrollment -> "COMPLETED".equalsIgnoreCase(enrollment.getStatus()))
                .count());
        payload.put("totalCredits", enrollments.stream()
                .map(StudentCourseEnrollment::getCredits)
                .filter(credits -> credits != null)
                .mapToLong(Integer::longValue)
                .sum());
        payload.put("students", studentRepository.findByDeletedIsFalseOrderByIdDesc().size());
        payload.put("enrollmentsByStatus", enrollments.stream()
                .collect(Collectors.groupingBy(
                        enrollment -> enrollment.getStatus() == null || enrollment.getStatus().isBlank()
                                ? "ENROLLED" : enrollment.getStatus(),
                        LinkedHashMap::new,
                        Collectors.counting())));
        return payload;
    }

    private void validateEnrollment(StudentCourseEnrollment input) {
        if (input.getStudentId() == null) {
            throw new IllegalArgumentException("Select a student for the enrollment");
        }
        if (input.getCourseId() == null) {
            throw new IllegalArgumentException("Select a course for the enrollment");
        }
    }

    private String fullName(AdmissionStudent student) {
        String name = ((student.getFirstname() == null ? "" : student.getFirstname()) + " "
                + (student.getLastname() == null ? "" : student.getLastname())).trim();
        return name.isEmpty() ? "Student" : name;
    }
}
