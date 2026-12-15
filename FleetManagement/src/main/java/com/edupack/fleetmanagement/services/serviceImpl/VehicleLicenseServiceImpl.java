package com.edupack.fleetmanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.fleetmanagement.Model.CurrentVehicleLicense;
import com.edupack.fleetmanagement.Model.Vehicle;
import com.edupack.fleetmanagement.Repositories.CurrentVehicleLicenseRepository;
import com.edupack.fleetmanagement.Repositories.VehicleRepository;
import com.edupack.fleetmanagement.services.VehicleLicenseService;
import com.edupack.fleetmanagement.services.commands.CreateVehicleLicenseCommand;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class VehicleLicenseServiceImpl implements VehicleLicenseService {

    private final CurrentVehicleLicenseRepository licenseRepository;
    private final VehicleRepository vehicleRepository;

    @Override
    public List<CurrentVehicleLicense> findAll() {
        return licenseRepository.findAll((root, query, cb) -> cb.isFalse(root.get("deleted")));
    }

    @Override
    public Page<CurrentVehicleLicense> findAll(Pageable pageable, String searchQuery) {
        Specification<CurrentVehicleLicense> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.isFalse(root.get("deleted")));
            if (StringUtils.hasText(searchQuery)) {
                String like = "%" + searchQuery.trim().toLowerCase() + "%";
                predicates.add(criteriaBuilder.or(
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("licenseType")), like),
                        criteriaBuilder.like(criteriaBuilder.lower(
                                root.join("vehicle").get("registrationNumber")), like)
                ));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        return licenseRepository.findAll(spec, pageable);
    }

    @Override
    public CurrentVehicleLicense findById(Long id) {
        CurrentVehicleLicense license = licenseRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Vehicle license not found with id: " + id));
        if (license.isDeleted()) {
            throw new RecordNotFoundException("Vehicle license not found with id: " + id);
        }
        return license;
    }

    @Override
    public List<CurrentVehicleLicense> findExpiring(int days) {
        LocalDate today = LocalDate.now();
        LocalDate horizon = today.plusDays(Math.max(0, days));
        return licenseRepository
                .findByValidUntilBetweenAndVehicleDeletedFalseOrderByValidUntilAsc(today, horizon)
                .stream()
                .filter(license -> !license.isDeleted())
                .toList();
    }

    @Override
    public CurrentVehicleLicense create(CreateVehicleLicenseCommand command) {
        validate(command);
        CurrentVehicleLicense license = new CurrentVehicleLicense();
        applyCommand(license, command);
        return licenseRepository.save(license);
    }

    @Override
    public CurrentVehicleLicense update(Long id, CreateVehicleLicenseCommand command) {
        CurrentVehicleLicense license = findById(id);
        validate(command);
        applyCommand(license, command);
        return licenseRepository.save(license);
    }

    @Override
    public void delete(Long id) {
        CurrentVehicleLicense license = findById(id);
        licenseRepository.delete(license);
    }

    private void applyCommand(CurrentVehicleLicense license, CreateVehicleLicenseCommand command) {
        Vehicle vehicle = vehicleRepository.findById(command.getVehicleId())
                .filter(found -> !found.isDeleted())
                .orElseThrow(() -> new RecordNotFoundException(
                        "Vehicle not found with id: " + command.getVehicleId()));
        license.setVehicle(vehicle);
        license.setLicenseType(command.getLicenseType().trim());
        license.setValidFrom(command.getValidFrom());
        license.setValidUntil(command.getValidUntil());
    }

    private void validate(CreateVehicleLicenseCommand command) {
        if (!StringUtils.hasText(command.getLicenseType())) {
            throw new InvalidRequestException("License type is required");
        }
        if (command.getValidFrom() != null && command.getValidUntil() != null
                && command.getValidUntil().isBefore(command.getValidFrom())) {
            throw new InvalidRequestException("License valid until date cannot be before the valid from date");
        }
    }
}
