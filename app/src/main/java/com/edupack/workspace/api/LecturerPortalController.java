package com.edupack.workspace.api;

import com.edupack.workspace.models.LecturerCourseAssignment;
import com.edupack.workspace.models.LecturerProfile;
import com.edupack.workspace.repositories.LecturerAssignmentRepository;
import com.edupack.workspace.repositories.LecturerProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1/lecturer-portal")
@RequiredArgsConstructor
public class LecturerPortalController {

    private final LecturerProfileRepository profileRepository;
    private final LecturerAssignmentRepository assignmentRepository;

    @GetMapping("/profiles")
    public List<LecturerProfile> profiles() {
        return profileRepository.findByDeletedFalseOrderByIdDesc();
    }

    @PostMapping("/profiles")
    @Transactional
    public LecturerProfile createProfile(@RequestBody LecturerProfile input) {
        if (input.getEmployeeId() == null) {
            throw new IllegalArgumentException("Select an employee for the lecturer profile");
        }
        if (profileRepository.existsByEmployeeId(input.getEmployeeId())) {
            throw new IllegalArgumentException("This employee already has a lecturer profile");
        }
        input.setId(null);
        input.setActive(true);
        input.setDeleted(false);
        return profileRepository.save(input);
    }

    @PutMapping("/profiles/{id}")
    @Transactional
    public LecturerProfile updateProfile(@PathVariable Long id, @RequestBody LecturerProfile input) {
        LecturerProfile existing = profileRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Lecturer profile not found"));
        if (input.getEmployeeId() == null) {
            throw new IllegalArgumentException("Select an employee for the lecturer profile");
        }
        if (profileRepository.existsByEmployeeIdAndIdIsNot(input.getEmployeeId(), id)) {
            throw new IllegalArgumentException("This employee already has a lecturer profile");
        }
        input.setId(existing.getId());
        input.setDeleted(existing.isDeleted());
        return profileRepository.save(input);
    }

    @DeleteMapping("/profiles/{id}")
    @Transactional
    public void deleteProfile(@PathVariable Long id) {
        LecturerProfile existing = profileRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Lecturer profile not found"));
        existing.setDeleted(true);
        existing.setActive(false);
        profileRepository.save(existing);
    }

    @GetMapping("/assignments")
    public List<LecturerCourseAssignment> assignments(@RequestParam(required = false) Long lecturerId) {
        return lecturerId == null
                ? assignmentRepository.findByDeletedFalseOrderByIdDesc()
                : assignmentRepository.findByLecturerIdAndDeletedFalseOrderByIdDesc(lecturerId);
    }

    @PostMapping("/assignments")
    @Transactional
    public LecturerCourseAssignment createAssignment(@RequestBody LecturerCourseAssignment input) {
        validateAssignment(input);
        input.setId(null);
        input.setActive(true);
        input.setDeleted(false);
        return assignmentRepository.save(input);
    }

    @PutMapping("/assignments/{id}")
    @Transactional
    public LecturerCourseAssignment updateAssignment(@PathVariable Long id,
                                                     @RequestBody LecturerCourseAssignment input) {
        LecturerCourseAssignment existing = assignmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Course assignment not found"));
        validateAssignment(input);
        input.setId(existing.getId());
        input.setDeleted(existing.isDeleted());
        return assignmentRepository.save(input);
    }

    @DeleteMapping("/assignments/{id}")
    @Transactional
    public void deleteAssignment(@PathVariable Long id) {
        LecturerCourseAssignment existing = assignmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Course assignment not found"));
        existing.setDeleted(true);
        existing.setActive(false);
        assignmentRepository.save(existing);
    }

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard() {
        List<LecturerProfile> profiles = profileRepository.findByDeletedFalseOrderByIdDesc();
        List<LecturerCourseAssignment> assignments = assignmentRepository.findByDeletedFalseOrderByIdDesc();
        long activeLecturers = profiles.stream()
                .filter(profile -> "ACTIVE".equalsIgnoreCase(profile.getStatus()))
                .count();
        long weeklyHours = assignments.stream()
                .map(LecturerCourseAssignment::getWeeklyHours)
                .filter(hours -> hours != null)
                .mapToLong(Integer::longValue)
                .sum();
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("totalLecturers", profiles.size());
        payload.put("activeLecturers", activeLecturers);
        payload.put("totalAssignments", assignments.size());
        payload.put("activeAssignments", assignments.stream()
                .filter(assignment -> "ACTIVE".equalsIgnoreCase(assignment.getStatus()))
                .count());
        payload.put("weeklyHours", weeklyHours);
        return payload;
    }

    private void validateAssignment(LecturerCourseAssignment input) {
        if (input.getLecturerId() == null) {
            throw new IllegalArgumentException("Select a lecturer for the assignment");
        }
        if (input.getCourseId() == null) {
            throw new IllegalArgumentException("Select a course for the assignment");
        }
    }
}
