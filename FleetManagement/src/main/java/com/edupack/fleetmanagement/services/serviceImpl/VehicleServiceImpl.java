package com.edupack.fleetmanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.fleetmanagement.Model.Vehicle;
import com.edupack.fleetmanagement.Repositories.VehicleRepository;
import com.edupack.fleetmanagement.services.VehicleService;
import com.edupack.fleetmanagement.services.commands.CreateVehicleCommand;
import com.edupack.fleetmanagement.services.dto.VehicleMaintenanceScheduleItem;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class VehicleServiceImpl implements VehicleService {

    private static final Set<String> VALID_TYPES =
            Set.of("SEDAN", "SUV", "VAN", "MINIBUS", "BUS", "TRUCK", "PICKUP");
    private static final Set<String> VALID_FUELS =
            Set.of("PETROL", "DIESEL", "ELECTRIC", "HYBRID");
    private static final Set<String> VALID_STATUS =
            Set.of("AVAILABLE", "IN_USE", "MAINTENANCE", "RETIRED");

    private final VehicleRepository vehicleRepository;

    @Override
    public List<Vehicle> findAll() {
        return vehicleRepository.findAll((root, query, cb) -> cb.isFalse(root.get("deleted")));
    }

    @Override
    public Page<Vehicle> findAll(Pageable pageable, String searchQuery) {
        Specification<Vehicle> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.isFalse(root.get("deleted")));
            if (StringUtils.hasText(searchQuery)) {
                String like = "%" + searchQuery.trim().toLowerCase() + "%";
                predicates.add(criteriaBuilder.or(
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("registrationNumber")), like),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("make")), like),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("model")), like),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("status")), like),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("assignedDriver")), like)
                ));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        return vehicleRepository.findAll(spec, pageable);
    }

    @Override
    public Vehicle findById(Long id) {
        return vehicleRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new RecordNotFoundException("Vehicle not found with id: " + id));
    }

    @Override
    public Vehicle create(CreateVehicleCommand command) {
        validate(null, command);
        Vehicle vehicle = new Vehicle();
        applyCommand(vehicle, command);
        return vehicleRepository.save(vehicle);
    }

    @Override
    public Vehicle update(Long id, CreateVehicleCommand command) {
        Vehicle vehicle = findById(id);
        validate(vehicle, command);
        applyCommand(vehicle, command);
        return vehicleRepository.save(vehicle);
    }

    @Override
    public void delete(Long id) {
        Vehicle vehicle = findById(id);
        vehicle.setDeleted(true);
        vehicle.setStatus("RETIRED");
        vehicleRepository.save(vehicle);
    }

    private void applyCommand(Vehicle vehicle, CreateVehicleCommand command) {
        vehicle.setRegistrationNumber(command.getRegistrationNumber().trim().toUpperCase());
        vehicle.setMake(command.getMake().trim());
        vehicle.setModel(command.getModel().trim());
        vehicle.setModelYear(command.getModelYear());
        vehicle.setColor(command.getColor());
        vehicle.setVehicleType(command.getVehicleType());
        vehicle.setFuelType(command.getFuelType());
        vehicle.setCapacity(command.getCapacity() == null ? 4 : command.getCapacity());
        vehicle.setCurrentMileage(command.getCurrentMileage() == null ? 0.0 : command.getCurrentMileage());
        vehicle.setInsuranceExpiry(command.getInsuranceExpiry());
        vehicle.setLicenseExpiry(command.getLicenseExpiry());
        vehicle.setStatus(command.getStatus());
        vehicle.setAssignedDriver(command.getAssignedDriver());
        vehicle.setNotes(command.getNotes());
    }

    @Override
    public List<VehicleMaintenanceScheduleItem> getMaintenanceSchedule(int days) {
        LocalDate today = LocalDate.now();
        LocalDate horizon = today.plusDays(Math.max(0, days));

        List<VehicleMaintenanceScheduleItem> schedule = new ArrayList<>();
        for (Vehicle vehicle : vehicleRepository.findAll((root, query, cb) -> cb.isFalse(root.get("deleted")))) {
            addIfExpiring(schedule, vehicle, "LICENSE", vehicle.getLicenseExpiry(), today, horizon);
            addIfExpiring(schedule, vehicle, "INSURANCE", vehicle.getInsuranceExpiry(), today, horizon);
        }
        schedule.sort(Comparator.comparingLong(VehicleMaintenanceScheduleItem::getDaysRemaining));
        return schedule;
    }

    private void addIfExpiring(List<VehicleMaintenanceScheduleItem> schedule,
                               Vehicle vehicle, String documentType,
                               LocalDate expiry, LocalDate today, LocalDate horizon) {
        if (expiry == null || expiry.isAfter(horizon) || expiry.isBefore(today)) {
            return;
        }
        schedule.add(new VehicleMaintenanceScheduleItem(
                vehicle.getId(),
                vehicle.getRegistrationNumber(),
                vehicle.getMake(),
                vehicle.getModel(),
                vehicle.getVehicleType(),
                vehicle.getStatus(),
                documentType,
                expiry,
                ChronoUnit.DAYS.between(today, expiry)));
    }

    private void validate(Vehicle current, CreateVehicleCommand command) {
        if (!VALID_TYPES.contains(command.getVehicleType())) {
            throw new InvalidRequestException("Invalid vehicle type: " + command.getVehicleType());
        }
        if (!VALID_FUELS.contains(command.getFuelType())) {
            throw new InvalidRequestException("Invalid fuel type: " + command.getFuelType());
        }
        if (!VALID_STATUS.contains(command.getStatus())) {
            throw new InvalidRequestException("Invalid vehicle status: " + command.getStatus());
        }
        Long currentId = current == null ? null : current.getId();
        vehicleRepository.findByRegistrationNumberIgnoreCase(command.getRegistrationNumber().trim())
                .filter(existing -> !existing.getId().equals(currentId))
                .ifPresent(existing -> {
                    throw new InvalidRequestException(
                            "A vehicle with registration " + command.getRegistrationNumber() + " already exists");
                });
    }
}
