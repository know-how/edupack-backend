package com.edupack.feesmanagement.api;

import com.edupack.feesmanagement.Models.FeeStructure;
import com.edupack.feesmanagement.services.FeeStructureService;
import com.edupack.feesmanagement.services.commands.CreateFeeStructure;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.Map;

@RestController
@Tag(name = "Fees Management")
@RequestMapping("/v1/fees-management")
public class FeeStructureController {
    private final FeeStructureService feeStructureService;

    public FeeStructureController(FeeStructureService feeStructureService) {
        this.feeStructureService = feeStructureService;
    }

    @PostMapping("/fee-structure/create")
    @Operation(summary = "Create fee structure (DRAFT)")
    public FeeStructure createFeeStructure(@RequestBody CreateFeeStructure createFeeStructure) {
        return feeStructureService.create(createFeeStructure);
    }

    @GetMapping("/fee-structure/all")
    @Operation(summary = "Get all fee structures")
    public Collection<FeeStructure> getFeeType() {
        return feeStructureService.findAll();
    }

    @GetMapping("/get-fee-structure-by-id/{feeStructureId}")
    @Operation(summary = "Get fee structure by id")
    public FeeStructure getFeeStructure(@PathVariable Long feeStructureId) {
        return feeStructureService.findById(feeStructureId);
    }

    @GetMapping("/fee-structure/{feeStructureId}/detail")
    @Operation(summary = "Get fee structure with items and totals")
    public Map<String, Object> detail(@PathVariable Long feeStructureId) {
        return feeStructureService.detail(feeStructureId);
    }

    @GetMapping("/all-fee-structures-pageable")
    @Operation(summary = "Get all fee structures pageable")
    public Page<FeeStructure> getAllPageableFeeStructure(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String searchQuery,
            @RequestParam(defaultValue = "id,asc") String[] sort) {
        Sort sorting = Sort.by(Sort.Direction.fromString(sort[1]), sort[0]);
        if (sort.length > 2) {
            for (int i = 2; i < sort.length; i += 2) {
                sorting = sorting.and(Sort.by(Sort.Direction.fromString(sort[i + 1]), sort[i]));
            }
        }
        Pageable pageable = PageRequest.of(page, size, sorting);
        return feeStructureService.findAllAndDeletedIsFalse(pageable, searchQuery);
    }

    @PatchMapping("/fee-structure/update/{feeStructureId}")
    @Operation(summary = "Update a DRAFT fee structure")
    public FeeStructure update(@PathVariable long feeStructureId, @RequestBody CreateFeeStructure createFeeStructure) {
        createFeeStructure.setId(feeStructureId);
        return feeStructureService.update(createFeeStructure);
    }

    @PostMapping("/fee-structure/{feeStructureId}/publish")
    @Operation(summary = "Publish a DRAFT fee structure and lock it")
    public FeeStructure publish(@PathVariable Long feeStructureId) {
        return feeStructureService.publish(feeStructureId);
    }

    @PostMapping("/fee-structure/{feeStructureId}/archive")
    @Operation(summary = "Archive a fee structure")
    public FeeStructure archive(@PathVariable Long feeStructureId) {
        return feeStructureService.archive(feeStructureId);
    }

    @PostMapping("/fee-structure/{feeStructureId}/new-version")
    @Operation(summary = "Create a new DRAFT version from an existing structure")
    public FeeStructure newVersion(@PathVariable Long feeStructureId) {
        return feeStructureService.createNewVersion(feeStructureId);
    }

    @PostMapping("/fee-structure/{feeStructureId}/duplicate/{academicYearId}")
    @Operation(summary = "Duplicate a fee structure to another academic year")
    public FeeStructure duplicate(@PathVariable Long feeStructureId, @PathVariable Long academicYearId,
                                  @RequestParam(required = false) String name) {
        return feeStructureService.duplicateToAcademicYear(feeStructureId, academicYearId, name);
    }

    @Operation(summary = "Activate/Deactivate Fee Structure")
    @GetMapping("/activate-fee-structure/{feeStructureId}/{status}")
    public FeeStructure activateFeeStructure(
            @PathVariable("feeStructureId") Long feeStructureId,
            @PathVariable("status") boolean status) {
        return feeStructureService.activateOrDeactivate(feeStructureId, status);
    }

    @DeleteMapping("/delete-fee-structure/{feeStructureId}")
    @Operation(summary = "Permanently delete a draft fee structure")
    public void delete(@PathVariable long feeStructureId) {
        feeStructureService.delete(feeStructureId);
    }

    @DeleteMapping("/soft-delete-fee-structure/{feeStructureId}")
    @Operation(summary = "Soft delete a fee structure")
    public void softDelete(@PathVariable long feeStructureId) {
        feeStructureService.pseudoDelete(feeStructureId);
    }
}
