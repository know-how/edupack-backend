package com.edupack.fleetmanagement.services.serviceImpl;

import com.edupack.assetmanagement.Model.Asset;
import com.edupack.assetmanagement.Model.AssetMaintenance;
import com.edupack.assetmanagement.services.AssetService;
import com.edupack.assetmanagement.services.commands.MaintainAssetCommand;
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
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional
public class VehicleExpenseServiceImpl implements VehicleExpenseService {

    private final VehicleExpenseRepository expenseRepository;
    private final VehicleRepository vehicleRepository;
    private final AssetService assetService;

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
        expense = expenseRepository.saveAndFlush(expense);
        postToAssetLedger(expense, command);
        return expenseRepository.save(expense);
    }

    @Override
    public VehicleExpense update(Long id, CreateVehicleExpenseCommand command) {
        VehicleExpense expense = findById(id);
        validate(command);
        if (expense.getJournalEntryId() != null) {
            boolean materialChange = !Objects.equals(expense.getExpenseDate(), command.getExpenseDate())
                    || !Objects.equals(expense.getExpenseType(), command.getExpenseType())
                    || expense.getExpenseCost() == null || command.getExpenseCost() == null
                    || expense.getExpenseCost().compareTo(command.getExpenseCost()) != 0
                    || expense.getVehicle() == null || command.getVehicleId() == null
                    || !Objects.equals(expense.getVehicle().getId(), command.getVehicleId());
            if (materialChange) {
                throw new InvalidRequestException(
                        "This fleet expense has already been posted to the asset ledger; only notes may be changed");
            }
            expense.setNotes(trimToNull(command.getNotes()));
            if (command.getDescription() != null) {
                expense.setDescription(trimToNull(command.getDescription()));
            }
            return expenseRepository.save(expense);
        }
        applyCommand(expense, command);
        postToAssetLedger(expense, command);
        return expenseRepository.save(expense);
    }

    @Override
    public void delete(Long id) {
        VehicleExpense expense = findById(id);
        if (expense.getJournalEntryId() != null) {
            throw new InvalidRequestException(
                    "This fleet expense has already been posted to the asset ledger and cannot be deleted");
        }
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
        expense.setCapitalized(Boolean.TRUE.equals(command.getCapitalize()));
        expense.setBudgetId(command.getBudgetId());
        expense.setCreditAccountNumber(trimToNull(command.getCreditAccountNumber()));
    }

    private void postToAssetLedger(VehicleExpense expense, CreateVehicleExpenseCommand command) {
        Vehicle vehicle = expense.getVehicle();
        if (vehicle == null || vehicle.getAssetId() == null
                || expense.getExpenseCost() == null || expense.getExpenseCost().signum() <= 0) {
            return;
        }
        Asset asset;
        try {
            asset = assetService.get(vehicle.getAssetId());
        } catch (RecordNotFoundException ex) {
            return;
        }
        if ("DISPOSED".equalsIgnoreCase(asset.getStatus())) {
            return;
        }
        boolean capitalize = Boolean.TRUE.equals(command.getCapitalize());
        String description = StringUtils.hasText(expense.getDescription())
                ? expense.getDescription() : expense.getNotes();
        AssetMaintenance maintenance = assetService.maintain(vehicle.getAssetId(), new MaintainAssetCommand(
                expense.getExpenseType(),
                description,
                expense.getExpenseDate(),
                "Fleet Expense",
                expense.getExpenseCost(),
                null,
                capitalize,
                command.getBudgetId(),
                command.getCreditAccountNumber(),
                command.getFiscalYearId()));
        expense.setAssetMaintenanceId(maintenance.getId());
        expense.setJournalEntryId(maintenance.getJournalEntryId());
        expense.setCapitalized(capitalize);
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
