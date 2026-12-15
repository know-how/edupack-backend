package com.edupack.fleetmanagement.api;

import com.edupack.fleetmanagement.Model.VehicleManagerDetail;
import com.edupack.fleetmanagement.services.VehicleManagerService;
import com.edupack.fleetmanagement.services.commands.CreateVehicleManagerCommand;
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
@Tag(name = "Fleet — Managers")
@RequestMapping("/api/fleet/managers")
@RequiredArgsConstructor
public class VehicleManagerController {

    private final VehicleManagerService managerService;

    @GetMapping({"/all", "/", ""})
    public ResponseEntity<List<VehicleManagerDetail>> getAllManagers() {
        return ResponseEntity.ok(managerService.findAll());
    }

    @GetMapping("/pageable")
    public Page<VehicleManagerDetail> getPageableManagers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String searchQuery,
            @RequestParam(defaultValue = "id,asc") String[] sort
    ) {
        Pageable pageable = PageRequest.of(page, size, toSort(sort));
        return managerService.findAll(pageable, searchQuery);
    }

    @GetMapping("/{id}")
    public ResponseEntity<VehicleManagerDetail> getManager(@PathVariable Long id) {
        return ResponseEntity.ok(managerService.findById(id));
    }

    @PostMapping({"/", ""})
    public ResponseEntity<VehicleManagerDetail> createManager(
            @Valid @RequestBody CreateVehicleManagerCommand command) {
        return ResponseEntity.ok(managerService.create(command));
    }

    @PutMapping("/{id}")
    public ResponseEntity<VehicleManagerDetail> updateManager(
            @PathVariable Long id, @Valid @RequestBody CreateVehicleManagerCommand command) {
        return ResponseEntity.ok(managerService.update(id, command));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteManager(@PathVariable Long id) {
        managerService.delete(id);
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
