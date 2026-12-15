package com.edupack.fleetmanagement.api;

import com.edupack.fleetmanagement.Model.CurrentVehicleLicense;
import com.edupack.fleetmanagement.services.VehicleLicenseService;
import com.edupack.fleetmanagement.services.commands.CreateVehicleLicenseCommand;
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
@Tag(name = "Fleet — Licenses")
@RequestMapping("/api/fleet/licenses")
@RequiredArgsConstructor
public class VehicleLicenseController {

    private final VehicleLicenseService licenseService;

    @GetMapping({"/all", "/", ""})
    public ResponseEntity<List<CurrentVehicleLicense>> getAllLicenses() {
        return ResponseEntity.ok(licenseService.findAll());
    }

    @GetMapping("/pageable")
    public Page<CurrentVehicleLicense> getPageableLicenses(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String searchQuery,
            @RequestParam(defaultValue = "id,asc") String[] sort
    ) {
        Pageable pageable = PageRequest.of(page, size, toSort(sort));
        return licenseService.findAll(pageable, searchQuery);
    }

    @GetMapping("/expiring")
    public ResponseEntity<List<CurrentVehicleLicense>> getExpiringLicenses(
            @RequestParam(defaultValue = "30") int days) {
        return ResponseEntity.ok(licenseService.findExpiring(days));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CurrentVehicleLicense> getLicense(@PathVariable Long id) {
        return ResponseEntity.ok(licenseService.findById(id));
    }

    @PostMapping({"/", ""})
    public ResponseEntity<CurrentVehicleLicense> createLicense(
            @Valid @RequestBody CreateVehicleLicenseCommand command) {
        return ResponseEntity.ok(licenseService.create(command));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CurrentVehicleLicense> updateLicense(
            @PathVariable Long id, @Valid @RequestBody CreateVehicleLicenseCommand command) {
        return ResponseEntity.ok(licenseService.update(id, command));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLicense(@PathVariable Long id) {
        licenseService.delete(id);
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
