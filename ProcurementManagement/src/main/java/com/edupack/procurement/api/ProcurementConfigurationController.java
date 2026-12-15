package com.edupack.procurement.api;

import com.edupack.procurement.Model.ProcurementConfiguration;
import com.edupack.procurement.Model.ProcurementFundType;
import com.edupack.procurement.Model.ProcurementItemUnit;
import com.edupack.procurement.services.ProcurementConfigurationService;
import com.edupack.procurement.services.commands.CreateFundTypeCommand;
import com.edupack.procurement.services.commands.CreateItemUnitCommand;
import com.edupack.procurement.services.commands.UpdateFundTypeCommand;
import com.edupack.procurement.services.commands.UpdateItemUnitCommand;
import com.edupack.procurement.services.commands.UpdateProcurementConfigurationCommand;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Tag(name = "Procurement")
@RequestMapping("/v1/procurement")
@RequiredArgsConstructor
public class ProcurementConfigurationController {

    private final ProcurementConfigurationService configurationService;

    @GetMapping("/configuration")
    @Operation(summary = "Get the procurement configuration")
    public ProcurementConfiguration getConfiguration() {
        return configurationService.getConfiguration();
    }

    @PutMapping("/configuration")
    @Operation(summary = "Update the procurement configuration")
    public ProcurementConfiguration updateConfiguration(
            @RequestBody UpdateProcurementConfigurationCommand command) {
        return configurationService.updateConfiguration(command);
    }

    @GetMapping("/item-units")
    @Operation(summary = "List procurement item units")
    public List<ProcurementItemUnit> listItemUnits() {
        return configurationService.listItemUnits();
    }

    @PostMapping("/item-units")
    @Operation(summary = "Create a procurement item unit")
    public ResponseEntity<ProcurementItemUnit> createItemUnit(
            @RequestBody CreateItemUnitCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(configurationService.createItemUnit(command));
    }

    @PutMapping("/item-units/{id}")
    @Operation(summary = "Update a procurement item unit")
    public ProcurementItemUnit updateItemUnit(@PathVariable Long id,
                                              @RequestBody UpdateItemUnitCommand command) {
        return configurationService.updateItemUnit(id, command);
    }

    @DeleteMapping("/item-units/{id}")
    @Operation(summary = "Soft delete a procurement item unit")
    public ResponseEntity<Void> deleteItemUnit(@PathVariable Long id) {
        configurationService.deleteItemUnit(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/fund-types")
    @Operation(summary = "List procurement fund types")
    public List<ProcurementFundType> listFundTypes() {
        return configurationService.listFundTypes();
    }

    @PostMapping("/fund-types")
    @Operation(summary = "Create a procurement fund type")
    public ResponseEntity<ProcurementFundType> createFundType(
            @RequestBody CreateFundTypeCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(configurationService.createFundType(command));
    }

    @PutMapping("/fund-types/{id}")
    @Operation(summary = "Update a procurement fund type")
    public ProcurementFundType updateFundType(@PathVariable Long id,
                                              @RequestBody UpdateFundTypeCommand command) {
        return configurationService.updateFundType(id, command);
    }

    @DeleteMapping("/fund-types/{id}")
    @Operation(summary = "Soft delete a procurement fund type")
    public ResponseEntity<Void> deleteFundType(@PathVariable Long id) {
        configurationService.deleteFundType(id);
        return ResponseEntity.noContent().build();
    }
}
