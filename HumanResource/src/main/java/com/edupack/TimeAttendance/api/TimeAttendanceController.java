package com.edupack.TimeAttendance.api;

import com.edupack.TimeAttendance.context.models.HumanResourceTimeTracking;
import com.edupack.TimeAttendance.context.Repositories.HumanResourceTimeTrackingRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/time-attendance")
@RequiredArgsConstructor
@Tag(name = "Time & Attendance")
public class TimeAttendanceController {

    private final HumanResourceTimeTrackingRepository repository;

    @GetMapping
    @Operation(summary = "Get all time tracking records")
    public ResponseEntity<List<HumanResourceTimeTracking>> getAllRecords() {
        return ResponseEntity.ok(repository.findAll());
    }

    @PostMapping
    @Operation(summary = "Create a new time tracking record")
    public ResponseEntity<HumanResourceTimeTracking> createRecord(@RequestBody HumanResourceTimeTracking record) {
        return ResponseEntity.ok(repository.save(record));
    }
}
