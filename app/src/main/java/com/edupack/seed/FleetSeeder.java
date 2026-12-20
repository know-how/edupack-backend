package com.edupack.seed;

import com.edupack.assetmanagement.Model.Asset;
import com.edupack.assetmanagement.Model.AssetLocation;
import com.edupack.assetmanagement.Model.AssetTransfer;
import com.edupack.assetmanagement.services.AssetService;
import com.edupack.assetmanagement.services.commands.ApproveAssetTransferCommand;
import com.edupack.assetmanagement.services.commands.CreateAssetTransferCommand;
import com.edupack.assetmanagement.services.commands.ExecuteAssetTransferCommand;
import com.edupack.fleetmanagement.Model.Vehicle;
import com.edupack.fleetmanagement.services.VehicleExpenseService;
import com.edupack.fleetmanagement.services.VehicleService;
import com.edupack.fleetmanagement.services.commands.CreateVehicleCommand;
import com.edupack.fleetmanagement.services.commands.CreateVehicleExpenseCommand;
import com.edupack.parameters.campus.Models.Campus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class FleetSeeder {

    private final SeedContext context;
    private final VehicleService vehicleService;
    private final VehicleExpenseService vehicleExpenseService;
    private final AssetService assetService;

    private final Map<String, Vehicle> vehicles = new LinkedHashMap<>();

    public void seed() {
        Long ccId = context.getMainCostCenter() == null ? null : context.getMainCostCenter().getId();
        vehicles.put("HILUX", createVehicle("ADC-1234", "Toyota", "Hilux", 2023, "White", "PICKUP", "DIESEL", 5,
                "AVAILABLE", null, context.getMainCampus(), context.getMainLocation(), ccId,
                new BigDecimal("35000"), LocalDate.of(2023, 3, 15), 60, "INSTITUTIONAL"));
        vehicles.put("COROLLA", createVehicle("ABX-4321", "Toyota", "Corolla", 2022, "Silver", "SEDAN", "PETROL", 5,
                "IN_USE", "Tatenda Driver", context.getMainCampus(), context.getMainLocation(), ccId,
                new BigDecimal("22000"), LocalDate.of(2022, 7, 10), 60, "INSTITUTIONAL"));
        vehicles.put("TRANSIT", createVehicle("ADF-5566", "Ford", "Transit", 2021, "Blue", "VAN", "DIESEL", 3,
                "MAINTENANCE", null, context.getCityCampus(), context.getCityLocation(), ccId,
                new BigDecimal("30000"), LocalDate.of(2021, 5, 20), 60, "INSTITUTIONAL"));
        vehicles.put("MINIBUS", createVehicle("ADG-7788", "Isuzu", "NPR Minibus", 2020, "White", "MINIBUS", "DIESEL", 18,
                "IN_USE", "Kudzai Driver", context.getMainCampus(), context.getMainLocation(), ccId,
                new BigDecimal("45000"), LocalDate.of(2020, 9, 1), 60, "GRANT"));
        vehicles.put("TRUCK", createVehicle("ADH-9900", "Isuzu", "FVR Truck", 2018, "Yellow", "TRUCK", "DIESEL", 3,
                "AVAILABLE", "Simba Driver", context.getCityCampus(), context.getCityLocation(), ccId,
                new BigDecimal("52000"), LocalDate.of(2018, 2, 12), 60, "INSTITUTIONAL"));
        Vehicle oldVan = createVehicle("ADJ-1122", "Nissan", "NV350", 2016, "White", "VAN", "PETROL", 3,
                "AVAILABLE", null, context.getMainCampus(), context.getMainLocation(), ccId,
                new BigDecimal("18000"), LocalDate.of(2016, 4, 4), 60, "INSTITUTIONAL");
        vehicles.put("OLD_VAN", oldVan);
        // Retiring the vehicle disposes the linked fixed asset through the fleet -> asset contract.
        vehicleService.update(oldVan.getId(), buildUpdateCommand(oldVan, "RETIRED"));

        CreateVehicleExpenseCommand fuel = new CreateVehicleExpenseCommand();
        fuel.setVehicleId(vehicles.get("COROLLA").getId());
        fuel.setExpenseDate(LocalDate.now().minusDays(4));
        fuel.setExpenseType("Fuel");
        fuel.setDescription("Fuel top-up for field travel");
        fuel.setExpenseCost(new BigDecimal("120.50"));
        fuel.setCapitalize(false);
        vehicleExpenseService.create(fuel);

        CreateVehicleExpenseCommand repair = new CreateVehicleExpenseCommand();
        repair.setVehicleId(vehicles.get("TRANSIT").getId());
        repair.setExpenseDate(LocalDate.now().minusDays(2));
        repair.setExpenseType("Repairs");
        repair.setDescription("Gearbox overhaul (capitalised improvement)");
        repair.setExpenseCost(new BigDecimal("850.00"));
        repair.setCapitalize(true);
        vehicleExpenseService.create(repair);

        // Pending transfer request (to be approved/executed in the UI)
        Vehicle minibus = vehicles.get("MINIBUS");
        assetService.requestTransfer(minibus.getAssetId(), new CreateAssetTransferCommand(
                context.getCityCampus().getId(), context.getCityLocation().getId(), ccId,
                null, null, "Proposed reassignment of minibus to City Campus shuttle", LocalDate.now(),
                "Fleet Management", LocalDate.now().plusDays(3), "GRANT-CLEAR-2026-01", null, null));

        log.info("[demo-seed] Fleet: {} vehicles (available/in-use/maintenance/retired), 2 expenses, 1 pending transfer",
                vehicles.size());
    }

    /**
     * Executed after the depreciation run so the cutoff reallocation has accumulated depreciation to move.
     */
    public void completeTransfer() {
        Vehicle hilux = vehicles.get("HILUX");
        if (hilux == null || hilux.getAssetId() == null) {
            return;
        }
        Asset asset = assetService.get(hilux.getAssetId());
        AssetTransfer transfer = assetService.requestTransfer(asset.getId(), new CreateAssetTransferCommand(
                context.getCityCampus().getId(), context.getCityLocation().getId(),
                context.getMainCostCenter() == null ? null : context.getMainCostCenter().getId(),
                null, null, "Reallocation of pool vehicle to City Campus", LocalDate.now(),
                "Fleet Management", LocalDate.now().plusDays(1), null, "FLT-TRF-2026-001", "/seed/docs/fleet-transfer.pdf"));
        assetService.approveTransfer(transfer.getId(), new ApproveAssetTransferCommand(
                "Operations Manager", LocalDate.now(), "FLT-TRF-2026-001", "/seed/docs/fleet-transfer.pdf",
                LocalDate.now().plusDays(1), null));
        assetService.executeTransfer(transfer.getId(), new ExecuteAssetTransferCommand("Operations Manager", null));
        log.info("[demo-seed] Fleet transfer completed for {}", hilux.getRegistrationNumber());
    }

    private Vehicle createVehicle(String registration, String make, String model, Integer year, String color, String type,
                                  String fuel, int capacity, String status, String driver, Campus campus,
                                  AssetLocation location, Long costCenterId, BigDecimal acquisitionCost,
                                  LocalDate acquisitionDate, int usefulLifeMonths, String fundSource) {
        CreateVehicleCommand command = new CreateVehicleCommand();
        command.setRegistrationNumber(registration);
        command.setMake(make);
        command.setModel(model);
        command.setModelYear(year);
        command.setColor(color);
        command.setVehicleType(type);
        command.setFuelType(fuel);
        command.setCapacity(capacity);
        command.setCurrentMileage(0.0);
        command.setStatus(status);
        command.setAssignedDriver(driver);
        command.setCampusId(campus == null ? null : campus.getId());
        command.setLocationId(location == null ? null : location.getId());
        command.setCostCenterId(costCenterId);
        command.setFundSource(fundSource);
        command.setAcquisitionCost(acquisitionCost);
        command.setAcquisitionDate(acquisitionDate);
        command.setUsefulLifeMonths(usefulLifeMonths);
        command.setResidualValue(BigDecimal.ZERO);
        command.setDepreciationMethod("STRAIGHT_LINE");
        command.setCapitalize(true);
        command.setNotes("Seeded fleet vehicle");
        return vehicleService.create(command);
    }

    private CreateVehicleCommand buildUpdateCommand(Vehicle vehicle, String status) {
        CreateVehicleCommand command = new CreateVehicleCommand();
        command.setRegistrationNumber(vehicle.getRegistrationNumber());
        command.setMake(vehicle.getMake());
        command.setModel(vehicle.getModel());
        command.setModelYear(vehicle.getModelYear());
        command.setColor(vehicle.getColor());
        command.setVehicleType(vehicle.getVehicleType());
        command.setFuelType(vehicle.getFuelType());
        command.setCapacity(vehicle.getCapacity());
        command.setCurrentMileage(vehicle.getCurrentMileage());
        command.setInsuranceExpiry(vehicle.getInsuranceExpiry());
        command.setLicenseExpiry(vehicle.getLicenseExpiry());
        command.setStatus(status);
        command.setAssignedDriver(vehicle.getAssignedDriver());
        command.setNotes(vehicle.getNotes());
        command.setCampusId(vehicle.getCampusId());
        command.setLocationId(vehicle.getLocationId());
        command.setCostCenterId(vehicle.getCostCenterId());
        command.setDepartmentId(vehicle.getDepartmentId());
        command.setFundSource(vehicle.getFundSource());
        return command;
    }
}
