package com.edupack.assetmanagement.api;

import com.edupack.assetmanagement.Model.AssetCategory;
import com.edupack.assetmanagement.Model.AssetClassification;
import com.edupack.assetmanagement.Model.AssetGroup;
import com.edupack.assetmanagement.Model.AssetLocation;
import com.edupack.assetmanagement.Model.AssetType;
import com.edupack.assetmanagement.services.AssetConfigurationService;
import com.edupack.assetmanagement.services.commands.AssetGroupCommand;
import com.edupack.assetmanagement.services.commands.AssetLocationCommand;
import com.edupack.assetmanagement.services.commands.AssetTypeCommand;
import com.edupack.assetmanagement.services.commands.CategoryCommand;
import com.edupack.assetmanagement.services.commands.ClassificationCommand;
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
@Tag(name = "Asset Management")
@RequestMapping("/v1/assets")
@RequiredArgsConstructor
public class AssetConfigurationController {

    private final AssetConfigurationService assetConfigurationService;

    @Operation(summary = "List asset classifications")
    @GetMapping("/classifications")
    public ResponseEntity<List<AssetClassification>> listClassifications() {
        return ResponseEntity.ok(assetConfigurationService.listClassifications());
    }

    @Operation(summary = "Create an asset classification")
    @PostMapping("/classifications")
    public ResponseEntity<AssetClassification> createClassification(
            @RequestBody ClassificationCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(assetConfigurationService.createClassification(command));
    }

    @Operation(summary = "Update an asset classification")
    @PutMapping("/classifications/{id}")
    public ResponseEntity<AssetClassification> updateClassification(
            @PathVariable Long id,
            @RequestBody ClassificationCommand command) {
        return ResponseEntity.ok(assetConfigurationService.updateClassification(id, command));
    }

    @Operation(summary = "Delete an asset classification")
    @DeleteMapping("/classifications/{id}")
    public ResponseEntity<Void> deleteClassification(@PathVariable Long id) {
        assetConfigurationService.deleteClassification(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "List asset categories")
    @GetMapping("/categories")
    public ResponseEntity<List<AssetCategory>> listCategories() {
        return ResponseEntity.ok(assetConfigurationService.listCategories());
    }

    @Operation(summary = "Create an asset category")
    @PostMapping("/categories")
    public ResponseEntity<AssetCategory> createCategory(@RequestBody CategoryCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(assetConfigurationService.createCategory(command));
    }

    @Operation(summary = "Update an asset category")
    @PutMapping("/categories/{id}")
    public ResponseEntity<AssetCategory> updateCategory(@PathVariable Long id,
                                                        @RequestBody CategoryCommand command) {
        return ResponseEntity.ok(assetConfigurationService.updateCategory(id, command));
    }

    @Operation(summary = "Delete an asset category")
    @DeleteMapping("/categories/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        assetConfigurationService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "List asset types")
    @GetMapping("/types")
    public ResponseEntity<List<AssetType>> listTypes() {
        return ResponseEntity.ok(assetConfigurationService.listTypes());
    }

    @Operation(summary = "Create an asset type")
    @PostMapping("/types")
    public ResponseEntity<AssetType> createType(@RequestBody AssetTypeCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(assetConfigurationService.createType(command));
    }

    @Operation(summary = "Update an asset type")
    @PutMapping("/types/{id}")
    public ResponseEntity<AssetType> updateType(@PathVariable Long id,
                                                @RequestBody AssetTypeCommand command) {
        return ResponseEntity.ok(assetConfigurationService.updateType(id, command));
    }

    @Operation(summary = "Delete an asset type")
    @DeleteMapping("/types/{id}")
    public ResponseEntity<Void> deleteType(@PathVariable Long id) {
        assetConfigurationService.deleteType(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "List asset groups")
    @GetMapping("/groups")
    public ResponseEntity<List<AssetGroup>> listGroups() {
        return ResponseEntity.ok(assetConfigurationService.listGroups());
    }

    @Operation(summary = "Create an asset group")
    @PostMapping("/groups")
    public ResponseEntity<AssetGroup> createGroup(@RequestBody AssetGroupCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(assetConfigurationService.createGroup(command));
    }

    @Operation(summary = "Update an asset group")
    @PutMapping("/groups/{id}")
    public ResponseEntity<AssetGroup> updateGroup(@PathVariable Long id,
                                                  @RequestBody AssetGroupCommand command) {
        return ResponseEntity.ok(assetConfigurationService.updateGroup(id, command));
    }

    @Operation(summary = "Delete an asset group")
    @DeleteMapping("/groups/{id}")
    public ResponseEntity<Void> deleteGroup(@PathVariable Long id) {
        assetConfigurationService.deleteGroup(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "List asset locations")
    @GetMapping("/locations")
    public ResponseEntity<List<AssetLocation>> listLocations() {
        return ResponseEntity.ok(assetConfigurationService.listLocations());
    }

    @Operation(summary = "Create an asset location")
    @PostMapping("/locations")
    public ResponseEntity<AssetLocation> createLocation(
            @RequestBody AssetLocationCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(assetConfigurationService.createLocation(command));
    }

    @Operation(summary = "Update an asset location")
    @PutMapping("/locations/{id}")
    public ResponseEntity<AssetLocation> updateLocation(
            @PathVariable Long id,
            @RequestBody AssetLocationCommand command) {
        return ResponseEntity.ok(assetConfigurationService.updateLocation(id, command));
    }

    @Operation(summary = "Delete an asset location")
    @DeleteMapping("/locations/{id}")
    public ResponseEntity<Void> deleteLocation(@PathVariable Long id) {
        assetConfigurationService.deleteLocation(id);
        return ResponseEntity.noContent().build();
    }
}
