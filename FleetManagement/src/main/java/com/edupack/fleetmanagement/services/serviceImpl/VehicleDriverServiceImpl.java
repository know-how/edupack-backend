package com.edupack.fleetmanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.fleetmanagement.Model.VehicleDriver;
import com.edupack.fleetmanagement.Repositories.VehicleDriverRepository;
import com.edupack.fleetmanagement.services.VehicleDriverService;
import com.edupack.fleetmanagement.services.commands.CreateVehicleDriverCommand;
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
public class VehicleDriverServiceImpl implements VehicleDriverService {

    private final VehicleDriverRepository driverRepository;

    @Override
    public List<VehicleDriver> findAll() {
        return driverRepository.findAll((root, query, cb) -> cb.isFalse(root.get("deleted")));
    }

    @Override
    public Page<VehicleDriver> findAll(Pageable pageable, String searchQuery) {
        Specification<VehicleDriver> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.isFalse(root.get("deleted")));
            if (StringUtils.hasText(searchQuery)) {
                String like = "%" + searchQuery.trim().toLowerCase() + "%";
                predicates.add(criteriaBuilder.or(
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), like),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("licenseClass")), like),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("licenseNumber")), like)
                ));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        return driverRepository.findAll(spec, pageable);
    }

    @Override
    public VehicleDriver findById(Long id) {
        return driverRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new RecordNotFoundException("Vehicle driver not found with id: " + id));
    }

    @Override
    public VehicleDriver create(CreateVehicleDriverCommand command) {
        validate(null, command);
        VehicleDriver driver = new VehicleDriver();
        applyCommand(driver, command);
        return driverRepository.save(driver);
    }

    @Override
    public VehicleDriver update(Long id, CreateVehicleDriverCommand command) {
        VehicleDriver driver = findById(id);
        validate(driver, command);
        applyCommand(driver, command);
        return driverRepository.save(driver);
    }

    @Override
    public void delete(Long id) {
        VehicleDriver driver = findById(id);
        driver.setDeleted(true);
        driverRepository.save(driver);
    }

    private void applyCommand(VehicleDriver driver, CreateVehicleDriverCommand command) {
        driver.setName(command.getName().trim());
        driver.setLicenseClass(trimToNull(command.getLicenseClass()));
        driver.setLicenseNumber(trimToNull(command.getLicenseNumber()));
        driver.setLicenseCopyUrl(trimToNull(command.getLicenseCopyUrl()));
    }

    private void validate(VehicleDriver existing, CreateVehicleDriverCommand command) {
        if (!StringUtils.hasText(command.getName())) {
            throw new InvalidRequestException("Driver name is required");
        }
        if (StringUtils.hasText(command.getLicenseNumber())) {
            Long existingId = existing == null ? null : existing.getId();
            driverRepository.findByLicenseNumberIgnoreCaseAndDeletedFalse(command.getLicenseNumber().trim())
                    .filter(found -> !found.getId().equals(existingId))
                    .ifPresent(found -> {
                        throw new InvalidRequestException(
                                "A driver with license number " + command.getLicenseNumber() + " already exists");
                    });
        }
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
