package com.edupack.seed;

import com.edupack.assetmanagement.Model.Asset;
import com.edupack.assetmanagement.services.AssetService;
import com.edupack.assetmanagement.services.commands.MaintainAssetCommand;
import com.edupack.propertymanagement.Model.PropertyDetail;
import com.edupack.propertymanagement.services.PropertyManagementService;
import com.edupack.propertymanagement.services.commands.CommissionPropertyCommand;
import com.edupack.propertymanagement.services.commands.CreatePropertyCommand;
import com.edupack.propertymanagement.services.commands.OwnershipChangeCommand;
import com.edupack.propertymanagement.services.commands.PropertyComponentCommand;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Slf4j
@Component
@RequiredArgsConstructor
public class PropertySeeder {

    private final SeedContext context;
    private final PropertyManagementService propertyService;
    private final AssetService assetService;

    public void seed() {
        Long ccId = context.getMainCostCenter() == null ? null : context.getMainCostCenter().getId();
        PropertyDetail land = propertyService.create(new CreatePropertyCommand(
                "PROP-LAND-001", "Freehold", "Active", "LAND", context.getMainCampus().getId(),
                context.getMainLocation().getId(), ccId, null, "INSTITUTIONAL",
                new BigDecimal("250000"), LocalDate.of(2020, 1, 15), null, null, null,
                false, true, null, null, null, "University land parcel"));
        PropertyDetail adminBuilding = propertyService.create(new CreatePropertyCommand(
                "PROP-BLDG-001", "Freehold", "Active", "BUILDING", context.getMainCampus().getId(),
                context.getMainLocation().getId(), ccId, null, "INSTITUTIONAL",
                new BigDecimal("1200000"), LocalDate.of(2018, 3, 1), 480, new BigDecimal("100000"), "STRAIGHT_LINE",
                false, true, null, null, null, "Administration building"));
        PropertyDetail libraryBuilding = propertyService.create(new CreatePropertyCommand(
                "PROP-BLDG-002", "Freehold", "Active", "BUILDING", context.getCityCampus().getId(),
                context.getCityLocation().getId(), ccId, null, "GRANT",
                new BigDecimal("850000"), LocalDate.of(2019, 6, 15), 480, BigDecimal.ZERO, "STRAIGHT_LINE",
                false, true, null, null, null, "Library block"));
        PropertyDetail scienceBlock = propertyService.create(new CreatePropertyCommand(
                "PROP-BLDG-003", "Freehold", "Active", "BUILDING", context.getMainCampus().getId(),
                context.getMainLocation().getId(), ccId, null, "INSTITUTIONAL",
                new BigDecimal("300000"), LocalDate.of(2025, 1, 10), 480, BigDecimal.ZERO, "STRAIGHT_LINE",
                true, true, null, null, null, "New science block under construction"));
        PropertyDetail oldGatehouse = propertyService.create(new CreatePropertyCommand(
                "PROP-BLDG-004", "Freehold", "Active", "BUILDING", context.getMainCampus().getId(),
                context.getMainLocation().getId(), ccId, null, "INSTITUTIONAL",
                new BigDecimal("80000"), LocalDate.of(2019, 5, 1), 240, BigDecimal.ZERO, "STRAIGHT_LINE",
                false, true, null, null, null, "Old gatehouse (to be sold)"));
        context.setOldGatehouse(oldGatehouse);

        // Component accounting: one physical property maps to multiple separately depreciated assets
        propertyService.addComponent(adminBuilding.getId(), new PropertyComponentCommand(
                "Roof structure", "ROOF", new BigDecimal("150000"), LocalDate.of(2020, 1, 15), 240,
                BigDecimal.ZERO, "STRAIGHT_LINE", true, null, null, null, "Replacement roof component"));
        propertyService.addComponent(adminBuilding.getId(), new PropertyComponentCommand(
                "HVAC system", "HVAC", new BigDecimal("90000"), LocalDate.of(2021, 2, 1), 120,
                BigDecimal.ZERO, "STRAIGHT_LINE", true, null, null, null, "Air conditioning plant"));
        propertyService.addComponent(libraryBuilding.getId(), new PropertyComponentCommand(
                "Passenger lift", "LIFT", new BigDecimal("120000"), LocalDate.of(2021, 8, 1), 180,
                BigDecimal.ZERO, "STRAIGHT_LINE", true, null, null, null, "Library passenger lift"));

        // Construction in progress: accumulate costs then commission to the building asset
        Asset cipAsset = assetService.get(scienceBlock.getAssetId());
        assetService.maintain(cipAsset.getId(), new MaintainAssetCommand(
                "Construction progress", "Concrete and steel works", LocalDate.now().minusDays(20), "Contractor",
                new BigDecimal("50000"), null, true, null, null, null));
        propertyService.commission(scienceBlock.getId(), new CommissionPropertyCommand(
                LocalDate.now(), LocalDate.now(), 480, BigDecimal.ZERO, "STRAIGHT_LINE", null));

        // Ownership change submitted as a cross-campus asset transfer request (pending)
        propertyService.changeOwnership(adminBuilding.getId(), new OwnershipChangeCommand(
                1, LocalDate.now(), "INTERNAL_REALLOCATION", "Edupack University", "Edupack University",
                null, null, LocalDate.of(2018, 3, 1), null,
                context.getCityCampus().getId(), context.getCityLocation().getId(), ccId, null,
                LocalDate.now().plusDays(2), false, null, null, null));

        log.info("[demo-seed] Properties: land, 4 buildings, 3 components, 1 CIP commissioned, 1 pending transfer");
    }

    public void sellOldGatehouse() {
        PropertyDetail oldGatehouse = context.getOldGatehouse();
        if (oldGatehouse == null) {
            return;
        }
        propertyService.changeOwnership(oldGatehouse.getId(), new OwnershipChangeCommand(
                2, LocalDate.now(), "SALE", "Edupack Alumni Trust", "Edupack University", null, null,
                LocalDate.of(2019, 5, 1), LocalDate.now(),
                null, null, null, null, LocalDate.now(), true,
                new BigDecimal("120000"), "Edupack Alumni Trust", null));
        log.info("[demo-seed] Property sale recorded for {} (disposal + gain/loss posted)", oldGatehouse.getAccountNumber());
    }
}
