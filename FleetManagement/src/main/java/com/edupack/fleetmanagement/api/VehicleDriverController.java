package com.edupack.fleetmanagement.api;

import com.edupack.fleetmanagement.Model.VehicleDriver;
import com.edupack.fleetmanagement.services.VehicleDriverService;
import com.edupack.fleetmanagement.services.commands.CreateVehicleDriverCommand;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Fleet — Drivers")
@RequestMapping("/api/fleet/drivers")
@RequiredArgsConstructor
public class VehicleDriverController {

    private final VehicleDriverService driverService;

    @GetMapping({"/all", "/", ""})
    public ResponseEntity<List<VehicleDriver>> getAllDrivers() {
        return ResponseEntity.ok(driverService.findAll());
    }

    @GetMapping("/pageable")
    public Page<VehicleDriver> getPageableDrivers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String searchQuery,
            @RequestParam(defaultValue = "id,asc") String[] sort
    ) {
        Pageable pageable = PageRequest.of(page, size, toSort(sort));
        return driverService.findAll(pageable, searchQuery);
    }

    @GetMapping("/{id}")
    public ResponseEntity<VehicleDriver> getDriver(@PathVariable Long id) {
        return ResponseEntity.ok(driverService.findById(id));
    }

    @PostMapping({"/", ""})
    public ResponseEntity<VehicleDriver> createDriver(
            @Valid @RequestBody CreateVehicleDriverCommand command) {
        return ResponseEntity.ok(driverService.create(command));
    }

    @PutMapping("/{id}")
    public ResponseEntity<VehicleDriver> updateDriver(@PathVariable Long id,
                                                      @Valid @RequestBody CreateVehicleDriverCommand command) {
        return ResponseEntity.ok(driverService.update(id, command));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDriver(@PathVariable Long id) {
        driverService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private Sort toSort(String[] sort) {
        if (sort == null || sort.length == 0) {
            return Sort.by(Sort.Direction.ASC, "id");
        }
        if (sort.length == 1) {
            String[] parts = sort[0].split(",");
            return Sort.by(Sort.Direction.fromString(parts.length > 1 ? parts[1] : "asc"), parts[0]);
        }
        Sort sorting = Sort.by(Sort.Direction.fromString(sort[1]), sort[0]);
        for (int i = 2; i + 1 < sort.length; i += 2) {
            sorting = sorting.and(Sort.by(Sort.Direction.fromString(sort[i + 1]), sort[i]));
        }
        return sorting;
    }
}
