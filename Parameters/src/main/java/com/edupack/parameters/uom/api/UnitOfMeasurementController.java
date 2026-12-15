package com.edupack.parameters.uom.api;

import com.edupack.parameters.uom.context.CreateUnitOfMeasurementCommand;
import com.edupack.parameters.uom.context.UnitOfMeasurement;
import com.edupack.parameters.uom.context.UnitOfMeasurementService;
import com.edupack.parameters.uom.context.UpdateUnitOfMeasurementCommand;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collection;

@RestController
@Tag(name = "System Settings")
@RequestMapping("/v1/settings/units-of-measurement")
@AllArgsConstructor
public class UnitOfMeasurementController {

    private final UnitOfMeasurementService unitOfMeasurementService;

    @GetMapping
    @Operation(summary = "Get units of measurement (paginated)")
    public Page<UnitOfMeasurement> findAll(@PageableDefault(sort = "name") Pageable pageable,
                                           @RequestParam(name = "search", required = false) String search) {
        return unitOfMeasurementService.findAllAndDeletedIsFalse(pageable, search);
    }

    @GetMapping("/all")
    @Operation(summary = "Get all active units of measurement")
    public Collection<UnitOfMeasurement> findAllActive() {
        return unitOfMeasurementService.findAllActive();
    }

    @PostMapping
    @Operation(summary = "Create a unit of measurement")
    public ResponseEntity<UnitOfMeasurement> create(
            @Valid @RequestBody CreateUnitOfMeasurementCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED).body(unitOfMeasurementService.create(command));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a unit of measurement")
    public UnitOfMeasurement update(@PathVariable long id,
                                    @Valid @RequestBody UpdateUnitOfMeasurementCommand command) {
        command.setId(id);
        return unitOfMeasurementService.update(command);
    }

    @GetMapping("/activate/{id}/{status}")
    @Operation(summary = "Activate or deactivate a unit of measurement")
    public UnitOfMeasurement activate(@PathVariable long id, @PathVariable boolean status) {
        return unitOfMeasurementService.activateOrDeactivate(id, status);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a unit of measurement")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        unitOfMeasurementService.pseudoDelete(id);
        return ResponseEntity.noContent().build();
    }
}
