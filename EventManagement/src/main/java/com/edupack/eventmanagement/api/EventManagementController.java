package com.edupack.eventmanagement.api;

import com.edupack.eventmanagement.service.EventManagementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@Tag(name = "Event Management")
@RequestMapping("/v1/events")
@RequiredArgsConstructor
public class EventManagementController {

    private final EventManagementService eventManagementService;

    @GetMapping("/all")
    @Operation(summary = "List all events")
    public List<Map<String, Object>> all() {
        return eventManagementService.all();
    }

    @GetMapping("/upcoming")
    @Operation(summary = "List upcoming events")
    public List<Map<String, Object>> upcoming(@RequestParam(defaultValue = "10") int limit) {
        return eventManagementService.upcoming(limit);
    }

    @GetMapping("/list")
    @Operation(summary = "Filter events by status, type and search text")
    public List<Map<String, Object>> list(@RequestParam(required = false) String status,
                                          @RequestParam(required = false) String type,
                                          @RequestParam(required = false) String search) {
        return eventManagementService.list(status, type, search);
    }

    @GetMapping("/summary")
    @Operation(summary = "Event management dashboard metrics")
    public Map<String, Object> summary() {
        return eventManagementService.summary();
    }

    @GetMapping("/categories")
    @Operation(summary = "Event types and categories")
    public Map<String, Object> categories() {
        return eventManagementService.categories();
    }

    @GetMapping("/calendar")
    @Operation(summary = "Unified calendar items from events, HR leave, semesters, payroll, exams, projects and onboarding")
    public Map<String, Object> calendar(@RequestParam(required = false) String start,
                                        @RequestParam(required = false) String end,
                                        Authentication authentication) {
        return eventManagementService.calendar(start, end, authentication);
    }

    @GetMapping("/registrations")
    @Operation(summary = "List event registrations")
    public List<Map<String, Object>> registrations(@RequestParam(required = false) Long eventId,
                                                   @RequestParam(required = false) String status,
                                                   @RequestParam(required = false) String search) {
        return eventManagementService.registrations(eventId, status, search);
    }

    @PostMapping("/registrations/create")
    @Operation(summary = "Register an attendee for an event")
    public Map<String, Object> createRegistration(@RequestBody Map<String, Object> body) {
        return eventManagementService.createRegistration(body);
    }

    @PatchMapping("/registrations/{id}/status")
    @Operation(summary = "Update registration attendance status")
    public Map<String, Object> updateRegistrationStatus(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return eventManagementService.updateRegistrationStatus(id, body);
    }

    @DeleteMapping("/registrations/{id}")
    @Operation(summary = "Remove a registration")
    public Map<String, Object> deleteRegistration(@PathVariable Long id) {
        return eventManagementService.deleteRegistration(id);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get event details with registrations")
    public Map<String, Object> get(@PathVariable Long id) {
        return eventManagementService.get(id);
    }

    @PostMapping("/create")
    @Operation(summary = "Create an event")
    public Map<String, Object> create(@RequestBody Map<String, Object> body) {
        return eventManagementService.create(body);
    }

    @PutMapping("/update/{id}")
    @Operation(summary = "Update an event")
    public Map<String, Object> update(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return eventManagementService.update(id, body);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update event status")
    public Map<String, Object> updateStatus(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return eventManagementService.updateStatus(id, body);
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "Soft delete an event")
    public Map<String, Object> delete(@PathVariable Long id) {
        return eventManagementService.delete(id);
    }
}
