package com.edupack.fleetmanagement.api;

import com.edupack.fleetmanagement.Model.VehicleRequest;
import com.edupack.fleetmanagement.services.VehicleRequestService;
import com.edupack.fleetmanagement.services.commands.CompleteVehicleRequestCommand;
import com.edupack.fleetmanagement.services.commands.CreateVehicleRequestCommand;
import com.edupack.fleetmanagement.services.commands.VehicleRequestDecisionCommand;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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
@RequestMapping("/api/fleet/requests")
@RequiredArgsConstructor
public class VehicleRequestController {

    private final VehicleRequestService requestService;

    @GetMapping({"/all", "/", ""})
    public ResponseEntity<List<VehicleRequest>> getAllRequests() {
        return ResponseEntity.ok(requestService.findAll());
    }

    @GetMapping("/pageable")
    public Page<VehicleRequest> getPageableRequests(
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
        return requestService.findAll(pageable, searchQuery);
    }

    @GetMapping("/{id}")
    public ResponseEntity<VehicleRequest> getRequest(@PathVariable Long id) {
        return ResponseEntity.ok(requestService.findById(id));
    }

    @PostMapping({"/", ""})
    public ResponseEntity<VehicleRequest> createRequest(
            @Valid @RequestBody CreateVehicleRequestCommand command) {
        return ResponseEntity.ok(requestService.create(command));
    }

    @PutMapping("/{id}")
    public ResponseEntity<VehicleRequest> updateRequest(@PathVariable Long id,
                                                        @Valid @RequestBody CreateVehicleRequestCommand command) {
        return ResponseEntity.ok(requestService.update(id, command));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRequest(@PathVariable Long id) {
        requestService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ---- Workflow transitions -------------------------------------------------
    // Approval, assignment and dispatch decisions are restricted to fleet
    // managers (or admins). Request creation, updates and listing stay open
    // to any authenticated user.

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('ROLE_FLEET_MANAGER', 'FLEET_MANAGER', 'ROLE_ADMIN', 'ADMIN')")
    public ResponseEntity<VehicleRequest> approve(@PathVariable Long id,
                                                  @RequestBody(required = false) VehicleRequestDecisionCommand command) {
        return ResponseEntity.ok(requestService.approve(id,
                command == null ? null : command.getComment()));
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('ROLE_FLEET_MANAGER', 'FLEET_MANAGER', 'ROLE_ADMIN', 'ADMIN')")
    public ResponseEntity<VehicleRequest> reject(@PathVariable Long id,
                                                 @RequestBody(required = false) VehicleRequestDecisionCommand command) {
        return ResponseEntity.ok(requestService.reject(id,
                command == null ? null : command.getComment()));
    }

    @PostMapping("/{id}/assign")
    @PreAuthorize("hasAnyRole('ROLE_FLEET_MANAGER', 'FLEET_MANAGER', 'ROLE_ADMIN', 'ADMIN')")
    public ResponseEntity<VehicleRequest> assign(@PathVariable Long id,
                                                 @Valid @RequestBody VehicleRequestDecisionCommand command) {
        return ResponseEntity.ok(requestService.assign(id, command));
    }

    @PostMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('ROLE_FLEET_MANAGER', 'FLEET_MANAGER', 'ROLE_ADMIN', 'ADMIN')")
    public ResponseEntity<VehicleRequest> complete(
            @PathVariable Long id,
            @RequestBody(required = false) CompleteVehicleRequestCommand command) {
        return ResponseEntity.ok(requestService.complete(id,
                command == null ? null : command.getTripStartOdometer(),
                command == null ? null : command.getTripEndOdometer()));
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('ROLE_FLEET_MANAGER', 'FLEET_MANAGER', 'ROLE_ADMIN', 'ADMIN')")
    public ResponseEntity<VehicleRequest> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(requestService.cancel(id));
    }
}
