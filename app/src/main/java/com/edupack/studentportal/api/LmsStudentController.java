package com.edupack.studentportal.api;

import com.edupack.workspace.lms.service.LmsPortalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@Tag(name = "Student Portal LMS")
@RequestMapping("/v1/student-portal/lms")
@RequiredArgsConstructor
public class LmsStudentController {

    private final LmsPortalService service;

    @GetMapping("/me")
    public Map<String, Object> me(Principal principal, @RequestParam(required = false) Long studentId) {
        return service.studentProfile(principal == null ? null : principal.getName(), studentId);
    }

    @GetMapping("/modules")
    @Operation(summary = "Programme modules, enrolled content and virtual classrooms")
    public Map<String, Object> modules(Principal principal, @RequestParam(required = false) Long studentId) {
        return service.studentModules(principal == null ? null : principal.getName(), studentId);
    }

    @GetMapping("/assignments")
    @Operation(summary = "Assignments, quizzes and tests from enrolled modules with submission status")
    public List<Map<String, Object>> assignments(Principal principal, @RequestParam(required = false) Long studentId) {
        return service.studentAssignments(principal == null ? null : principal.getName(), studentId);
    }

    @PostMapping("/submissions")
    @Operation(summary = "Submit or update an assignment submission")
    public Map<String, Object> submit(@RequestBody Map<String, Object> body, Principal principal,
                                      @RequestParam(required = false) Long studentId) {
        return service.submitAssignment(principal == null ? null : principal.getName(), body, studentId);
    }

    @GetMapping("/classrooms")
    public List<Map<String, Object>> classrooms(Principal principal, @RequestParam(required = false) Long studentId) {
        return service.studentClassrooms(principal == null ? null : principal.getName(), studentId);
    }

    @PostMapping("/upload")
    @Operation(summary = "Upload assignment submission attachment")
    public Map<String, Object> upload(@RequestParam("file") MultipartFile file) {
        return service.upload(file);
    }
}
