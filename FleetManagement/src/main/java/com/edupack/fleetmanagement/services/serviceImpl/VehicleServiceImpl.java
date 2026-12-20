package com.edupack.fleetmanagement.services.serviceImpl;

import com.edupack.assetmanagement.Model.Asset;
import com.edupack.assetmanagement.services.AssetService;
import com.edupack.assetmanagement.services.commands.CreateAssetTransferCommand;
import com.edupack.assetmanagement.services.commands.DisposeAssetCommand;
import com.edupack.assetmanagement.services.commands.RegisterFleetAssetCommand;
import com.edupack.assetmanagement.services.commands.UpdateAssetCommand;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.fleetmanagement.Model.Vehicle;
import com.edupack.fleetmanagement.Repositories.CurrentVehicleLicenseRepository;
import com.edupack.fleetmanagement.Repositories.VehicleDailyLogRepository;
import com.edupack.fleetmanagement.Repositories.VehicleExpenseRepository;
import com.edupack.fleetmanagement.Repositories.VehicleRepository;
import com.edupack.fleetmanagement.Repositories.VehicleRequestRepository;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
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
    private final VehicleRequestRepository vehicleRequestRepository;
    private final VehicleDailyLogRepository vehicleDailyLogRepository;
    private final VehicleExpenseRepository vehicleExpenseRepository;
    private final CurrentVehicleLicenseRepository currentVehicleLicenseRepository;
    private final AssetService assetService;

    @Override
    public List<Vehicle> findAll() {
        List<Vehicle> vehicles = vehicleRepository.findAll((root, query, cb) -> cb.isFalse(root.get("deleted")));
        vehicles.forEach(this::enrich);
        return vehicles;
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
        Page<Vehicle> page = vehicleRepository.findAll(spec, pageable);
        page.getContent().forEach(this::enrich);
        return page;
    }

    @Override
    public Vehicle findById(Long id) {
        return enrich(vehicleRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new RecordNotFoundException("Vehicle not found with id: " + id)));
    }

    @Override
    public Vehicle create(CreateVehicleCommand command) {
        validate(null, command);
        Vehicle vehicle = new Vehicle();
        applyCommand(vehicle, command);
        vehicle = vehicleRepository.saveAndFlush(vehicle);

        if (command.getAssetId() != null) {
            linkExistingAsset(vehicle, command.getAssetId());
        } else {
            Asset asset = assetService.registerFromFleet(buildFleetAssetCommand(vehicle, command));
            mirrorAssetIntoVehicle(vehicle, asset);
        }
        return enrich(vehicleRepository.save(vehicle));
    }

    @Override
    public Vehicle update(Long id, CreateVehicleCommand command) {
        Vehicle vehicle = findById(id);
        validate(vehicle, command);

        Asset linkedAsset = null;
        if (vehicle.getAssetId() != null) {
            try {
                linkedAsset = assetService.get(vehicle.getAssetId());
            } catch (RecordNotFoundException ignored) {
                linkedAsset = null;
                vehicle.setAssetId(null);
            }
        }

        boolean movementRequested = false;
        if (linkedAsset != null && !isDisposed(linkedAsset)) {
            movementRequested = requestTransferIfOwnershipChanged(vehicle, linkedAsset, command);
        }

        applyCommand(vehicle, command);

        if (vehicle.getAssetId() == null) {
            if (command.getAssetId() != null) {
                linkExistingAsset(vehicle, command.getAssetId());
            } else {
                Asset asset = assetService.registerFromFleet(buildFleetAssetCommand(vehicle, command));
                mirrorAssetIntoVehicle(vehicle, asset);
            }
            vehicle = vehicleRepository.save(vehicle);
            return enrich(vehicle);
        }

        if (linkedAsset != null) {
            if ("RETIRED".equals(vehicle.getStatus())) {
                if (!isDisposed(linkedAsset)) {
                    assetService.dispose(linkedAsset.getId(), new DisposeAssetCommand(
                            LocalDate.now(), "FLEET_RETIREMENT",
                            StringUtils.hasText(command.getTransferReason())
                                    ? command.getTransferReason().trim()
                                    : "Vehicle retired from fleet",
                            vehicle.getAssignedDriver(), null, BigDecimal.ZERO, null, null, null));
                }
            } else if (!isDisposed(linkedAsset)) {
                syncAssetFromVehicle(vehicle, linkedAsset);
            }
        }
        return enrich(vehicleRepository.save(vehicle));
    }

    @Override
    public void delete(Long id) {
        Vehicle vehicle = findById(id);
        List<String> references = new ArrayList<>();
        if (vehicleRequestRepository.existsByVehicle_IdAndDeletedFalse(id)) references.add("vehicle requests");
        if (vehicleDailyLogRepository.existsByVehicle_IdAndDeletedFalse(id)) references.add("daily logs");
        if (vehicleExpenseRepository.existsByVehicle_IdAndDeletedFalse(id)) references.add("expenses");
        if (currentVehicleLicenseRepository.existsByVehicle_IdAndDeletedFalse(id)) references.add("licences");
        if (!references.isEmpty()) {
            throw new InvalidRequestException("Vehicle " + vehicle.getRegistrationNumber()
                    + " cannot be deleted because it is referenced by " + String.join(", ", references)
                    + "; retire or resolve those records first");
        }
        if (vehicle.getAssetId() != null) {
            try {
                Asset asset = assetService.get(vehicle.getAssetId());
                if (!isDisposed(asset)) {
                    assetService.dispose(asset.getId(), new DisposeAssetCommand(
                            LocalDate.now(), "FLEET_RETIREMENT",
                            "Vehicle deleted / retired from fleet",
                            vehicle.getAssignedDriver(), null, BigDecimal.ZERO, null, null, null));
                }
            } catch (RecordNotFoundException ignored) {
                // Asset no longer exists; continue retiring the vehicle.
            }
        }
        vehicle.setDeleted(true);
        vehicle.setStatus("RETIRED");
        vehicleRepository.save(vehicle);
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

    // ---- Asset linkage helpers --------------------------------------------------

    private void linkExistingAsset(Vehicle vehicle, Long assetId) {
        Asset asset = assetService.get(assetId);
        if (isDisposed(asset)) {
            throw new InvalidRequestException("A disposed asset cannot be linked to a vehicle");
        }
        if (vehicleRepository.existsByAssetIdAndDeletedFalseAndIdNot(asset.getId(), vehicle.getId())) {
            throw new InvalidRequestException("This asset is already linked to another vehicle");
        }
        Long assetCampusId = asset.getCampus() == null ? null : asset.getCampus().getId();
        if (vehicle.getCampusId() != null && assetCampusId != null
                && !vehicle.getCampusId().equals(assetCampusId)) {
            throw new InvalidRequestException(
                    "Selected campus does not match the linked asset; use the asset transfer workflow to move it");
        }
        mirrorAssetIntoVehicle(vehicle, asset);
        if (!isDisposed(asset)) {
            syncAssetFromVehicle(vehicle, asset);
        }
    }

    private void mirrorAssetIntoVehicle(Vehicle vehicle, Asset asset) {
        vehicle.setAssetId(asset.getId());
        if (asset.getCampus() != null) {
            vehicle.setCampusId(asset.getCampus().getId());
        }
        if (asset.getLocation() != null) {
            vehicle.setLocationId(asset.getLocation().getId());
        }
        if (asset.getCostCenter() != null) {
            vehicle.setCostCenterId(asset.getCostCenter().getId());
        }
        if (asset.getDepartmentId() != null) {
            vehicle.setDepartmentId(asset.getDepartmentId());
        }
        if (StringUtils.hasText(asset.getFundSource())) {
            vehicle.setFundSource(asset.getFundSource());
        }
    }

    private RegisterFleetAssetCommand buildFleetAssetCommand(Vehicle vehicle, CreateVehicleCommand command) {
        return new RegisterFleetAssetCommand(
                vehicle.getRegistrationNumber(),
                vehicle.getMake(),
                vehicle.getModel(),
                fleetCondition(vehicle.getStatus()),
                command.getAcquisitionCost(),
                command.getAcquisitionDate() != null ? command.getAcquisitionDate() : LocalDate.now(),
                command.getCampusId(),
                command.getLocationId(),
                command.getCostCenterId(),
                command.getDepartmentId(),
                command.getFundSource(),
                vehicle.getAssignedDriver(),
                command.getUsefulLifeMonths(),
                command.getResidualValue(),
                command.getDepreciationMethod(),
                command.getCapitalize(),
                command.getBudgetId(),
                command.getCreditAccountNumber(),
                command.getFiscalYearId(),
                vehicle.getNotes());
    }

    private boolean requestTransferIfOwnershipChanged(Vehicle vehicle, Asset asset, CreateVehicleCommand command) {
        Long currentCampus = vehicle.getCampusId() != null ? vehicle.getCampusId()
                : (asset.getCampus() != null ? asset.getCampus().getId() : null);
        Long currentLocation = vehicle.getLocationId() != null ? vehicle.getLocationId()
                : (asset.getLocation() != null ? asset.getLocation().getId() : null);
        Long currentCostCenter = vehicle.getCostCenterId() != null ? vehicle.getCostCenterId()
                : (asset.getCostCenter() != null ? asset.getCostCenter().getId() : null);
        Long currentDepartment = vehicle.getDepartmentId() != null ? vehicle.getDepartmentId() : asset.getDepartmentId();
        String currentFund = StringUtils.hasText(vehicle.getFundSource())
                ? vehicle.getFundSource() : asset.getFundSource();

        boolean campusChanged = command.getCampusId() != null && !Objects.equals(command.getCampusId(), currentCampus);
        boolean locationChanged = command.getLocationId() != null && !Objects.equals(command.getLocationId(), currentLocation);
        boolean costCenterChanged = command.getCostCenterId() != null && !Objects.equals(command.getCostCenterId(), currentCostCenter);
        boolean departmentChanged = command.getDepartmentId() != null && !Objects.equals(command.getDepartmentId(), currentDepartment);
        boolean fundChanged = command.getFundSource() != null
                && !Objects.equals(trimUpper(command.getFundSource()), trimUpper(currentFund));
        if (!campusChanged && !locationChanged && !costCenterChanged && !departmentChanged && !fundChanged) {
            return false;
        }
        if ("RETIRED".equalsIgnoreCase(command.getStatus())) {
            throw new InvalidRequestException("A retired vehicle cannot be transferred between campuses");
        }
        Long targetCampus = command.getCampusId() != null ? command.getCampusId() : currentCampus;
        if (targetCampus == null) {
            throw new InvalidRequestException("Select a destination campus to transfer the vehicle");
        }
        CreateAssetTransferCommand transfer = new CreateAssetTransferCommand(
                targetCampus,
                locationChanged ? command.getLocationId() : null,
                costCenterChanged ? command.getCostCenterId() : null,
                departmentChanged ? command.getDepartmentId() : null,
                fundChanged ? trimUpper(command.getFundSource()) : null,
                StringUtils.hasText(command.getTransferReason())
                        ? command.getTransferReason().trim()
                        : "Fleet vehicle relocation: " + vehicle.getRegistrationNumber(),
                LocalDate.now(),
                StringUtils.hasText(command.getRequestedBy()) ? command.getRequestedBy().trim() : "Fleet Management",
                command.getTransferEffectiveDate() != null ? command.getTransferEffectiveDate() : LocalDate.now().plusDays(1),
                command.getFundingClearanceReference(),
                null,
                null);
        assetService.requestTransfer(asset.getId(), transfer);
        return true;
    }

    private void syncAssetFromVehicle(Vehicle vehicle, Asset asset) {
        String registration = vehicle.getRegistrationNumber();
        String assetName = vehicle.getMake() + " " + vehicle.getModel() + " (" + registration + ")";
        String status = "MAINTENANCE".equalsIgnoreCase(vehicle.getStatus()) ? "FAULT" : "WORKING";
        assetService.update(asset.getId(), new UpdateAssetCommand(
                assetName,
                registration,
                null,
                null,
                null,
                fleetCondition(vehicle.getStatus()),
                vehicle.getMake(),
                vehicle.getModel(),
                null,
                null,
                vehicle.getNotes(),
                status,
                null,
                null,
                null,
                null,
                vehicle.getAssignedDriver(),
                null,
                null,
                null,
                null));
    }

    private void applyCommand(Vehicle vehicle, CreateVehicleCommand command) {
        vehicle.setRegistrationNumber(command.getRegistrationNumber().trim().toUpperCase(Locale.ROOT));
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
        vehicle.setAssignedDriver(StringUtils.hasText(command.getAssignedDriver())
                ? command.getAssignedDriver().trim() : null);
        vehicle.setNotes(command.getNotes());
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
        if (current != null && "RETIRED".equalsIgnoreCase(current.getStatus())
                && !"RETIRED".equalsIgnoreCase(command.getStatus())) {
            throw new InvalidRequestException("A retired vehicle cannot be reactivated");
        }
        if (current != null && command.getAssetId() != null && current.getAssetId() != null
                && !Objects.equals(command.getAssetId(), current.getAssetId())) {
            throw new InvalidRequestException("Vehicle is already linked to an asset");
        }
        if (command.getAcquisitionCost() != null && command.getAcquisitionCost().signum() < 0) {
            throw new InvalidRequestException("Acquisition cost cannot be negative");
        }
        if (command.getUsefulLifeMonths() != null && command.getUsefulLifeMonths() <= 0) {
            throw new InvalidRequestException("Useful life (months) must be greater than zero");
        }
        Long currentId = current == null ? null : current.getId();
        vehicleRepository.findByRegistrationNumberIgnoreCase(command.getRegistrationNumber().trim())
                .filter(existing -> !existing.getId().equals(currentId))
                .ifPresent(existing -> {
                    throw new InvalidRequestException(
                            "A vehicle with registration " + command.getRegistrationNumber() + " already exists");
                });
    }

    private Vehicle enrich(Vehicle vehicle) {
        if (vehicle == null || vehicle.getAssetId() == null) {
            return vehicle;
        }
        try {
            Asset asset = assetService.get(vehicle.getAssetId());
            vehicle.setAssetNumber(asset.getAssetNumber());
            vehicle.setAssetStatus(asset.getStatus());
        } catch (RecordNotFoundException ignored) {
            vehicle.setAssetNumber(null);
            vehicle.setAssetStatus(null);
        }
        return vehicle;
    }

    private boolean isDisposed(Asset asset) {
        return asset != null && "DISPOSED".equalsIgnoreCase(asset.getStatus());
    }

    private String fleetCondition(String vehicleStatus) {
        return "MAINTENANCE".equalsIgnoreCase(vehicleStatus) ? "Non-Functional" : "Functional";
    }

    private String trimUpper(String value) {
        return StringUtils.hasText(value) ? value.trim().toUpperCase(Locale.ROOT) : null;
    }
}
