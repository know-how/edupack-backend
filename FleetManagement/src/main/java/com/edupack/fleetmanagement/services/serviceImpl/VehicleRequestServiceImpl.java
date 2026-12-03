package com.edupack.fleetmanagement.services.serviceImpl;

import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.fleetmanagement.Model.Vehicle;
import com.edupack.fleetmanagement.Model.VehicleRequest;
import com.edupack.fleetmanagement.Repositories.VehicleRepository;
import com.edupack.fleetmanagement.Repositories.VehicleRequestRepository;
import com.edupack.fleetmanagement.services.VehicleRequestService;
import com.edupack.fleetmanagement.services.commands.CreateVehicleRequestCommand;
import com.edupack.fleetmanagement.services.commands.VehicleRequestDecisionCommand;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class VehicleRequestServiceImpl implements VehicleRequestService {

    private final VehicleRequestRepository requestRepository;
    private final VehicleRepository vehicleRepository;

    @Override
    public List<VehicleRequest> findAll() {
        return requestRepository.findAll((root, query, cb) -> cb.isFalse(root.get("deleted")));
    }

    @Override
    public Page<VehicleRequest> findAll(Pageable pageable, String searchQuery) {
        Specification<VehicleRequest> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.isFalse(root.get("deleted")));
            if (StringUtils.hasText(searchQuery)) {
                String like = "%" + searchQuery.trim().toLowerCase() + "%";
                predicates.add(criteriaBuilder.or(
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("requestReference")), like),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("requestedBy")), like),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("department")), like),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("purpose")), like),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("destination")), like),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("status")), like)
                ));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        return requestRepository.findAll(spec, pageable);
    }

    @Override
    public VehicleRequest findById(Long id) {
        return requestRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Vehicle request not found with id: " + id));
    }

    @Override
    public VehicleRequest create(CreateVehicleRequestCommand command) {
        VehicleRequest request = new VehicleRequest();
        request.setRequestReference(command.getRequestReference() != null
                ? command.getRequestReference()
                : nextReference());
        applyCommand(request, command);
        return requestRepository.save(request);
    }

    @Override
    public VehicleRequest update(Long id, CreateVehicleRequestCommand command) {
        VehicleRequest request = findById(id);
        if (!"REQUESTED".equals(request.getStatus())) {
            throw new IllegalArgumentException(
                    "Only requests in REQUESTED status can be edited (current: " + request.getStatus() + ")");
        }
        applyCommand(request, command);
        return requestRepository.save(request);
    }

    @Override
    public VehicleRequest approve(Long id, String comment) {
        VehicleRequest request = findById(id);
        requireStatus(request, "REQUESTED");
        request.setStatus("APPROVED");
        request.setApprovedBy(currentUsername());
        request.setApprovalDate(LocalDate.now());
        request.setApprovalComment(comment);
        return requestRepository.save(request);
    }

    @Override
    public VehicleRequest reject(Long id, String comment) {
        VehicleRequest request = findById(id);
        requireStatus(request, "REQUESTED");
        request.setStatus("REJECTED");
        request.setApprovedBy(currentUsername());
        request.setApprovalDate(LocalDate.now());
        request.setApprovalComment(comment);
        return requestRepository.save(request);
    }

    @Override
    public VehicleRequest assign(Long id, VehicleRequestDecisionCommand command) {
        VehicleRequest request = findById(id);
        requireStatus(request, "APPROVED");
        if (command.getVehicleId() == null) {
            throw new IllegalArgumentException("A vehicle must be selected to assign the request");
        }
        Vehicle vehicle = vehicleRepository.findById(command.getVehicleId())
                .orElseThrow(() -> new RecordNotFoundException("Vehicle not found with id: " + command.getVehicleId()));
        if (!"AVAILABLE".equals(vehicle.getStatus())) {
            throw new IllegalArgumentException("Vehicle " + vehicle.getRegistrationNumber()
                    + " is not available (status: " + vehicle.getStatus() + ")");
        }
        request.setVehicle(vehicle);
        request.setDriverName(command.getDriverName());
        request.setStatus("ASSIGNED");
        // Reflect the assignment on the vehicle itself
        vehicle.setStatus("IN_USE");
        vehicle.setAssignedDriver(command.getDriverName());
        vehicleRepository.save(vehicle);
        return requestRepository.save(request);
    }

    @Override
    public VehicleRequest complete(Long id) {
        VehicleRequest request = findById(id);
        requireStatus(request, "ASSIGNED");
        request.setStatus("COMPLETED");
        Vehicle vehicle = request.getVehicle();
        if (vehicle != null) {
            vehicle.setStatus("AVAILABLE");
            vehicle.setAssignedDriver(null);
            vehicleRepository.save(vehicle);
        }
        return requestRepository.save(request);
    }

    @Override
    public VehicleRequest cancel(Long id) {
        VehicleRequest request = findById(id);
        if (!"REQUESTED".equals(request.getStatus()) && !"APPROVED".equals(request.getStatus())) {
            throw new IllegalArgumentException(
                    "Only REQUESTED or APPROVED requests can be cancelled (current: " + request.getStatus() + ")");
        }
        request.setStatus("CANCELLED");
        return requestRepository.save(request);
    }

    @Override
    public void delete(Long id) {
        VehicleRequest request = findById(id);
        request.setDeleted(true);
        requestRepository.save(request);
    }

    private void applyCommand(VehicleRequest request, CreateVehicleRequestCommand command) {
        request.setRequestedBy(command.getRequestedBy().trim());
        request.setDepartment(command.getDepartment());
        request.setPurpose(command.getPurpose().trim());
        request.setDestination(command.getDestination());
        request.setPassengerCount(command.getPassengerCount() == null ? 1 : command.getPassengerCount());
        request.setDateNeeded(command.getDateNeeded());
        request.setReturnDate(command.getReturnDate());
        if (command.getReturnDate() != null && command.getDateNeeded() != null
                && command.getReturnDate().isBefore(command.getDateNeeded())) {
            throw new IllegalArgumentException("Return date cannot be before the date needed");
        }
        if (command.getVehicleId() != null) {
            request.setVehicle(vehicleRepository.findById(command.getVehicleId())
                    .orElseThrow(() -> new RecordNotFoundException(
                            "Vehicle not found with id: " + command.getVehicleId())));
        }
        request.setDriverName(command.getDriverName());
    }

    private void requireStatus(VehicleRequest request, String expected) {
        if (!expected.equals(request.getStatus())) {
            throw new IllegalArgumentException("Request " + request.getRequestReference()
                    + " must be in " + expected + " status to perform this action (current: "
                    + request.getStatus() + ")");
        }
    }

    private String nextReference() {
        long seq = requestRepository.count() + 1;
        return "VR-" + Year.now() + "-" + String.format("%04d", seq);
    }

    private String currentUsername() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null ? auth.getName() : "system";
    }
}
