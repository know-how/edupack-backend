package com.edupack.fleetmanagement.api;

import com.edupack.fleetmanagement.Model.VehicleDailyLog;
import com.edupack.fleetmanagement.services.VehicleDailyLogService;
import com.edupack.fleetmanagement.services.commands.CreateVehicleDailyLogCommand;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/fleet/daily-logs")
@RequiredArgsConstructor
public class VehicleDailyLogController {

    private final VehicleDailyLogService logService;

    @GetMapping({"/all", "/", ""})
    public ResponseEntity<List<VehicleDailyLog>> getAllLogs() {
        return ResponseEntity.ok(logService.findAll());
    }

    @GetMapping("/pageable")
    public Page<VehicleDailyLog> getPageableLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String searchQuery,
            @RequestParam(defaultValue = "id,asc") String[] sort
    ) {
        Sort sorting = Sort.by(Sort.Direction.fromString(sort[1]), sort[0]);
        if (sort.length > 2) {
            for (int i = 2; i < sort.length; i += 2) {
                sorting = sorting.and(Sort.by(Sort.Direction.fromString(sort[i + 1]), sort[i]));
            }
        }
        Pageable pageable = PageRequest.of(page, size, sorting);
        return logService.findAll(pageable, searchQuery);
    }

    @GetMapping("/{id}")
    public ResponseEntity<VehicleDailyLog> getLog(@PathVariable Long id) {
        return ResponseEntity.ok(logService.findById(id));
    }

    @PostMapping({"/", ""})
    public ResponseEntity<VehicleDailyLog> createLog(
            @Valid @RequestBody CreateVehicleDailyLogCommand command) {
        return ResponseEntity.ok(logService.create(command));
    }

    @PutMapping("/{id}")
    public ResponseEntity<VehicleDailyLog> updateLog(@PathVariable Long id,
                                                     @Valid @RequestBody CreateVehicleDailyLogCommand command) {
        return ResponseEntity.ok(logService.update(id, command));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLog(@PathVariable Long id) {
        logService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
