package com.edupack.fleetmanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.fleetmanagement.Model.VehicleManagerDetail;
import com.edupack.fleetmanagement.Repositories.VehicleManagerDetailRepository;
import com.edupack.fleetmanagement.services.VehicleManagerService;
import com.edupack.fleetmanagement.services.commands.CreateVehicleManagerCommand;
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
public class VehicleManagerServiceImpl implements VehicleManagerService {

    private final VehicleManagerDetailRepository managerRepository;

    @Override
    public List<VehicleManagerDetail> findAll() {
        return managerRepository.findAll((root, query, cb) -> cb.isFalse(root.get("deleted")));
    }

    @Override
    public Page<VehicleManagerDetail> findAll(Pageable pageable, String searchQuery) {
        Specification<VehicleManagerDetail> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.isFalse(root.get("deleted")));
            if (StringUtils.hasText(searchQuery)) {
                String like = "%" + searchQuery.trim().toLowerCase() + "%";
                predicates.add(criteriaBuilder.or(
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), like),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("email")), like),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("phoneNumber")), like)
                ));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        return managerRepository.findAll(spec, pageable);
    }

    @Override
    public VehicleManagerDetail findById(Long id) {
        VehicleManagerDetail manager = managerRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Vehicle manager not found with id: " + id));
        if (manager.isDeleted()) {
            throw new RecordNotFoundException("Vehicle manager not found with id: " + id);
        }
        return manager;
    }

    @Override
    public VehicleManagerDetail create(CreateVehicleManagerCommand command) {
        validate(command);
        VehicleManagerDetail manager = new VehicleManagerDetail();
        applyCommand(manager, command);
        return managerRepository.save(manager);
    }

    @Override
    public VehicleManagerDetail update(Long id, CreateVehicleManagerCommand command) {
        VehicleManagerDetail manager = findById(id);
        validate(command);
        applyCommand(manager, command);
        return managerRepository.save(manager);
    }

    @Override
    public void delete(Long id) {
        VehicleManagerDetail manager = findById(id);
        managerRepository.delete(manager);
    }

    private void applyCommand(VehicleManagerDetail manager, CreateVehicleManagerCommand command) {
        manager.setName(command.getName().trim());
        manager.setEmail(trimToNull(command.getEmail()));
        manager.setPhoneNumber(trimToNull(command.getPhoneNumber()));
    }

    private void validate(CreateVehicleManagerCommand command) {
        if (!StringUtils.hasText(command.getName())) {
            throw new InvalidRequestException("Manager name is required");
        }
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
