package com.edupack.fleetmanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.fleetmanagement.Model.Vehicle;
import com.edupack.fleetmanagement.Model.VehicleExpense;
import com.edupack.fleetmanagement.Repositories.VehicleExpenseRepository;
import com.edupack.fleetmanagement.Repositories.VehicleRepository;
import com.edupack.fleetmanagement.services.VehicleExpenseService;
import com.edupack.fleetmanagement.services.commands.CreateVehicleExpenseCommand;
import com.edupack.fleetmanagement.services.dto.VehicleExpenseSummary;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class VehicleExpenseServiceImpl implements VehicleExpenseService {

    private final VehicleExpenseRepository expenseRepository;
    private final VehicleRepository vehicleRepository;

    @Override
    public List<VehicleExpense> findAll() {
        return expenseRepository.findAll((root, query, cb) -> cb.isFalse(root.get("deleted")));
    }

    @Override
    public Page<VehicleExpense> findAll(Pageable pageable, String searchQuery) {
        Specification<VehicleExpense> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.isFalse(root.get("deleted")));
            if (StringUtils.hasText(searchQuery)) {
                String like = "%" + searchQuery.trim().toLowerCase() + "%";
                predicates.add(criteriaBuilder.or(
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("expenseType")), like),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("description")), like),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("notes")), like),
                        criteriaBuilder.like(criteriaBuilder.lower(
                                root.join("vehicle", JoinType.INNER).get("registrationNumber")), like)
                ));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        return expenseRepository.findAll(spec, pageable);
    }

    @Override
    public VehicleExpense findById(Long id) {
        return expenseRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new RecordNotFoundException("Vehicle expense not found with id: " + id));
    }

    @Override
    public List<VehicleExpense> findByVehicle(Long vehicleId) {
        return expenseRepository.findByVehicleIdAndDeletedFalse(vehicleId);
    }

    @Override
    public VehicleExpenseSummary getSummary() {
        BigDecimal total = expenseRepository.sumExpenseCost();
        return new VehicleExpenseSummary(
                total == null ? BigDecimal.ZERO : total,
                expenseRepository.countByDeletedFalse());
    }

    @Override
    public VehicleExpense create(CreateVehicleExpenseCommand command) {
        validate(command);
        VehicleExpense expense = new VehicleExpense();
        applyCommand(expense, command);
        return expenseRepository.save(expense);
    }

    @Override
    public VehicleExpense update(Long id, CreateVehicleExpenseCommand command) {
        VehicleExpense expense = findById(id);
        validate(command);
        applyCommand(expense, command);
        return expenseRepository.save(expense);
    }

    @Override
    public void delete(Long id) {
        VehicleExpense expense = findById(id);
        expense.setDeleted(true);
        expenseRepository.save(expense);
    }

    private void applyCommand(VehicleExpense expense, CreateVehicleExpenseCommand command) {
        Vehicle vehicle = vehicleRepository.findById(command.getVehicleId())
                .filter(found -> !found.isDeleted())
                .orElseThrow(() -> new RecordNotFoundException(
                        "Vehicle not found with id: " + command.getVehicleId()));
        expense.setExpenseDate(command.getExpenseDate());
        expense.setVehicle(vehicle);
        expense.setLastClosingMileage(command.getLastClosingMileage());
        expense.setExpenseType(command.getExpenseType().trim());
        expense.setDescription(trimToNull(command.getDescription()));
        expense.setExpenseCost(command.getExpenseCost());
        expense.setNotes(trimToNull(command.getNotes()));
    }

    private void validate(CreateVehicleExpenseCommand command) {
        if (command.getExpenseDate() == null) {
            throw new InvalidRequestException("Expense date is required");
        }
        if (!StringUtils.hasText(command.getExpenseType())) {
            throw new InvalidRequestException("Expense type is required");
        }
        if (command.getExpenseCost() == null || command.getExpenseCost().signum() < 0) {
            throw new InvalidRequestException("Expense cost must be zero or greater");
        }
        if (command.getLastClosingMileage() != null && command.getLastClosingMileage() < 0) {
            throw new InvalidRequestException("Last closing mileage cannot be negative");
        }
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
