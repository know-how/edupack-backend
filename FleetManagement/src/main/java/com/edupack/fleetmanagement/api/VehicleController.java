package com.edupack.fleetmanagement.api;

import com.edupack.fleetmanagement.Model.Vehicle;
import com.edupack.fleetmanagement.services.VehicleService;
import com.edupack.fleetmanagement.services.commands.CreateVehicleCommand;
import com.edupack.fleetmanagement.services.dto.VehicleMaintenanceScheduleItem;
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
@RequestMapping("/api/fleet/vehicles")
@RequiredArgsConstructor
public class VehicleController {

    private final VehicleService vehicleService;

    @GetMapping({"/all", "/", ""})
    public ResponseEntity<List<Vehicle>> getAllVehicles() {
        return ResponseEntity.ok(vehicleService.findAll());
    }

    @GetMapping("/pageable")
    public Page<Vehicle> getPageableVehicles(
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
        return vehicleService.findAll(pageable, searchQuery);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Vehicle> getVehicle(@PathVariable Long id) {
        return ResponseEntity.ok(vehicleService.findById(id));
    }

    /** Maintenance scheduler: license/insurance expiring within N days. */
    @GetMapping("/maintenance-schedule")
    public ResponseEntity<List<VehicleMaintenanceScheduleItem>> getMaintenanceSchedule(
            @RequestParam(defaultValue = "30") int days) {
        return ResponseEntity.ok(vehicleService.getMaintenanceSchedule(days));
    }

    @PostMapping({"/", ""})
    public ResponseEntity<Vehicle> createVehicle(@Valid @RequestBody CreateVehicleCommand command) {
        return ResponseEntity.ok(vehicleService.create(command));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Vehicle> updateVehicle(@PathVariable Long id,
                                                 @Valid @RequestBody CreateVehicleCommand command) {
        return ResponseEntity.ok(vehicleService.update(id, command));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVehicle(@PathVariable Long id) {
        vehicleService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
