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

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.feesmanagement.api
 * @DATE : 06/25/2025
 */
@RestController
@Tag(name = "Fees Management")
@RequestMapping("/v1/fees-management")
public class FeeStructureController {
    private final FeeStructureService feeStructureService;
    public FeeStructureController(FeeStructureService feeStructureService) {
        this.feeStructureService = feeStructureService;
    }

    @PostMapping("/fee-structure/create")
    @Operation(summary ="Create fee-structure")
    public FeeStructure createFeeStructure(@RequestBody CreateFeeStructure createFeeStructure) {
        return feeStructureService.create(createFeeStructure);
    }

    @GetMapping("/fee-structure/all")
    @Operation(summary ="Get all fee-structure")
    public Collection<FeeStructure> getFeeType(){
        return feeStructureService.findAll();
    }

    @GetMapping("/get-fee-structure-by-id/{feeStructureId}")
    @Operation(summary = "Get Fee type by id")
    public FeeStructure getFeeStructure(@PathVariable Long feeStructureId) {
        return feeStructureService.findById(feeStructureId);
    }

    @GetMapping("/all-fee-structures-pageable")
    @Operation(summary = "Get All Fee Structures Pageable")
    public Page<FeeStructure> getAllPageableFeeStructure(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String searchQuery,
            @RequestParam(defaultValue = "id,asc") String[] sort // Example: "name,asc" or "price,desc"
    ) {
        Sort sorting = Sort.by(Sort.Direction.fromString(sort[1]), sort[0]); // field, direction
        if (sort.length > 2) { // Handle multiple sort fields if needed, though usually one is enough for simple cases
            for (int i = 2; i < sort.length; i += 2) {
                sorting = sorting.and(Sort.by(Sort.Direction.fromString(sort[i+1]), sort[i]));
            }
        }

        Pageable pageable = PageRequest.of(page, size, sorting);
        return  feeStructureService.findAllAndDeletedIsFalse(pageable, searchQuery);
    }

    @PatchMapping("/fee-structure/update/{feeStructureId}")
    @Operation(summary = "Update fee component")
    public FeeStructure update(@PathVariable long feeStructureId, @RequestBody CreateFeeStructure createFeeStructure){
        createFeeStructure.setId(feeStructureId);
        return feeStructureService.update(createFeeStructure);
    }

    @Operation(summary = "Activate/Deactivate Fee Structure")
    @GetMapping("/activate-fee-structure/{feeStructureId}/{status}")
    public FeeStructure activateFeeStructure(
            @PathVariable("feeStructureId") Long feeStructureId,
            @PathVariable("status") boolean status) {
        return feeStructureService.activateOrDeactivate(feeStructureId, status);
    }

    @DeleteMapping("/delete-fee-structure/{feeStructureId}")
    @Operation(summary = "Permanently Delete fee-structure")
    public void delete(@PathVariable long feeStructureId) {
        feeStructureService.delete(feeStructureId);
    }

    @DeleteMapping("/soft-delete-fee-structure/{feeStructureId}")
    @Operation(summary = "Soft Delete fee-structure")
    public void softDelete(@PathVariable long feeStructureId) {
        feeStructureService.pseudoDelete(feeStructureId);
    }
}
