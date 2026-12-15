package com.edupack.fleetmanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.fleetmanagement.Model.Vehicle;
import com.edupack.fleetmanagement.Model.VehicleDailyLog;
import com.edupack.fleetmanagement.Model.VehicleRequest;
import com.edupack.fleetmanagement.Repositories.VehicleDailyLogRepository;
import com.edupack.fleetmanagement.Repositories.VehicleRepository;
import com.edupack.fleetmanagement.Repositories.VehicleRequestRepository;
import com.edupack.fleetmanagement.services.VehicleDailyLogService;
import com.edupack.fleetmanagement.services.commands.CreateVehicleDailyLogCommand;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class VehicleDailyLogServiceImpl implements VehicleDailyLogService {

    private final VehicleDailyLogRepository logRepository;
    private final VehicleRepository vehicleRepository;
    private final VehicleRequestRepository requestRepository;

    @Override
    public List<VehicleDailyLog> findAll() {
        return logRepository.findAll((root, query, cb) -> cb.isFalse(root.get("deleted")));
    }

    @Override
    public Page<VehicleDailyLog> findAll(Pageable pageable, String searchQuery) {
        Specification<VehicleDailyLog> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.isFalse(root.get("deleted")));
            if (StringUtils.hasText(searchQuery)) {
                String like = "%" + searchQuery.trim().toLowerCase() + "%";
                predicates.add(criteriaBuilder.or(
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("driverName")), like),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("tripPurpose")), like),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("maintenanceNotes")), like)
                ));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        return logRepository.findAll(spec, pageable);
    }

    @Override
    public VehicleDailyLog findById(Long id) {
        return logRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new RecordNotFoundException("Daily log not found with id: " + id));
    }

    @Override
    public VehicleDailyLog create(CreateVehicleDailyLogCommand command) {
        VehicleDailyLog log = new VehicleDailyLog();
        applyCommand(log, command);
        logRepository.save(log);
        bumpVehicleMileage(log);
        return log;
    }

    @Override
    public VehicleDailyLog update(Long id, CreateVehicleDailyLogCommand command) {
        VehicleDailyLog log = findById(id);
        applyCommand(log, command);
        logRepository.save(log);
        bumpVehicleMileage(log);
        return log;
    }

    @Override
    public void delete(Long id) {
        VehicleDailyLog log = findById(id);
        log.setDeleted(true);
        logRepository.save(log);
    }

    private void applyCommand(VehicleDailyLog log, CreateVehicleDailyLogCommand command) {
        Vehicle vehicle = vehicleRepository.findById(command.getVehicleId())
                .filter(found -> !found.isDeleted())
                .orElseThrow(() -> new RecordNotFoundException("Vehicle not found with id: " + command.getVehicleId()));
        if (command.getEndOdometer() != null && command.getStartOdometer() != null
                && command.getEndOdometer() < command.getStartOdometer()) {
            throw new InvalidRequestException("End odometer cannot be less than start odometer");
        }
        log.setLogDate(command.getLogDate());
        log.setVehicle(vehicle);
        log.setDriverName(command.getDriverName());
        log.setStartOdometer(command.getStartOdometer());
        log.setEndOdometer(command.getEndOdometer());
        log.setDistanceTravelled(computeDistance(command));
        log.setFuelLitres(command.getFuelLitres());
        log.setFuelCost(command.getFuelCost());
        log.setMaintenanceNotes(command.getMaintenanceNotes());
        log.setTripPurpose(command.getTripPurpose());
        if (command.getRequestId() != null) {
            VehicleRequest request = requestRepository.findById(command.getRequestId())
                    .filter(found -> !found.isDeleted())
                    .orElseThrow(() -> new InvalidRequestException(
                            "Vehicle request not found with id: " + command.getRequestId()));
            if (request.getVehicle() != null
                    && !request.getVehicle().getId().equals(vehicle.getId())) {
                throw new InvalidRequestException(
                        "Daily log vehicle does not match the vehicle assigned to request "
                                + request.getRequestReference());
            }
            log.setRequest(request);
        } else {
            log.setRequest(null);
        }
    }

    private Double computeDistance(CreateVehicleDailyLogCommand command) {
        if (command.getStartOdometer() != null && command.getEndOdometer() != null) {
            return command.getEndOdometer() - command.getStartOdometer();
        }
        return command.getDistanceTravelled();
    }

    private void bumpVehicleMileage(VehicleDailyLog log) {
        Vehicle vehicle = log.getVehicle();
        if (vehicle != null && log.getEndOdometer() != null
                && (vehicle.getCurrentMileage() == null || log.getEndOdometer() > vehicle.getCurrentMileage())) {
            vehicle.setCurrentMileage(log.getEndOdometer());
            vehicleRepository.save(vehicle);
        }
    }
}
