package com.edupack.lecturerportal.api;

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
@Tag(name = "Lecturer Portal LMS")
@RequestMapping("/v1/lecturer-portal/lms")
@RequiredArgsConstructor
public class LmsLecturerController {

    private final LmsPortalService service;

    @GetMapping("/courses")
    @Operation(summary = "Courses available to the lecturer portal")
    public Map<String, Object> courses(Principal principal) {
        return service.courses(principal == null ? null : principal.getName());
    }

    @GetMapping("/contents")
    public List<Map<String, Object>> contents(@RequestParam(required = false) Long courseId) {
        return service.contents(courseId);
    }

    @PostMapping("/contents")
    public Map<String, Object> createContent(@RequestBody Map<String, Object> body, Principal principal) {
        return service.createContent(body, principal == null ? null : principal.getName());
    }

    @PutMapping("/contents/{id}")
    public Map<String, Object> updateContent(@PathVariable Long id, @RequestBody Map<String, Object> body, Principal principal) {
        return service.updateContent(id, body, principal == null ? null : principal.getName());
    }

    @DeleteMapping("/contents/{id}")
    public Map<String, Object> deleteContent(@PathVariable Long id) {
        return service.deleteContent(id);
    }

    @PostMapping("/upload")
    @Operation(summary = "Upload course content or assignment attachment")
    public Map<String, Object> upload(@RequestParam("file") MultipartFile file) {
        return service.upload(file);
    }

    @GetMapping("/assignments")
    public List<Map<String, Object>> assignments(@RequestParam(required = false) Long courseId) {
        return service.assignments(courseId);
    }

    @PostMapping("/assignments")
    public Map<String, Object> createAssignment(@RequestBody Map<String, Object> body, Principal principal) {
        return service.createAssignment(body, principal == null ? null : principal.getName());
    }

    @PutMapping("/assignments/{id}")
    public Map<String, Object> updateAssignment(@PathVariable Long id, @RequestBody Map<String, Object> body, Principal principal) {
        return service.updateAssignment(id, body, principal == null ? null : principal.getName());
    }

    @DeleteMapping("/assignments/{id}")
    public Map<String, Object> deleteAssignment(@PathVariable Long id) {
        return service.deleteAssignment(id);
    }

    @PatchMapping("/assignments/{id}/publish")
    public Map<String, Object> publish(@PathVariable Long id, @RequestParam boolean published) {
        return service.publishAssignment(id, published);
    }

    @GetMapping("/assignments/{id}/submissions")
    public List<Map<String, Object>> submissions(@PathVariable Long id) {
        return service.submissions(id);
    }

    @PatchMapping("/submissions/{id}/grade")
    public Map<String, Object> grade(@PathVariable Long id, @RequestBody Map<String, Object> body, Principal principal) {
        return service.gradeSubmission(id, body, principal == null ? null : principal.getName());
    }

    @GetMapping("/classrooms")
    public List<Map<String, Object>> classrooms(@RequestParam(required = false) Long courseId) {
        return service.classrooms(courseId);
    }

    @PostMapping("/classrooms")
    public Map<String, Object> createClassroom(@RequestBody Map<String, Object> body, Principal principal) {
        return service.createClassroom(body, principal == null ? null : principal.getName());
    }

    @PutMapping("/classrooms/{id}")
    public Map<String, Object> updateClassroom(@PathVariable Long id, @RequestBody Map<String, Object> body, Principal principal) {
        return service.updateClassroom(id, body, principal == null ? null : principal.getName());
    }

    @DeleteMapping("/classrooms/{id}")
    public Map<String, Object> deleteClassroom(@PathVariable Long id) {
        return service.deleteClassroom(id);
    }

    @GetMapping("/reports")
    @Operation(summary = "Lecturer teaching reports, performance and history")
    public Map<String, Object> reports(Principal principal) {
        return service.lecturerReports(principal == null ? null : principal.getName());
    }
}
