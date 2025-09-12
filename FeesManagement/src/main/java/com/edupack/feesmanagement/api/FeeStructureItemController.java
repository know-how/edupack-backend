package com.edupack.feesmanagement.api;

import com.edupack.feesmanagement.Models.FeeStructureItem;
import com.edupack.feesmanagement.services.FeeStructureItemService;
import com.edupack.feesmanagement.services.commands.CreateFeeStructureItem;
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
public class FeeStructureItemController {
    private final FeeStructureItemService feeStructureItemService;
    public FeeStructureItemController(FeeStructureItemService feeStructureItemService) {
        this.feeStructureItemService = feeStructureItemService;
    }

    @PostMapping("/fee-structure-item/create")
    @Operation(summary ="Create fee-structure-item")
    public FeeStructureItem createFeeStructureItem(@RequestBody CreateFeeStructureItem createFeeStructureItem) {
        return feeStructureItemService.create(createFeeStructureItem);
    }

    @GetMapping("/fee-structure-item/all")
    @Operation(summary ="Get all fee-structure-item")
    public Collection<FeeStructureItem> getFeeStructureItems() {
        return feeStructureItemService.findAll();
    }

    @GetMapping("/get-fee-structure-item-by-id/{feeStructureItemId}")
    @Operation(summary = "Get Fee type by id")
    public FeeStructureItem getFeeStructureItem(@PathVariable Long feeStructureItemId) {
        return feeStructureItemService.findById(feeStructureItemId);
    }

    @GetMapping("/all-fee-structure-items-pageable")
    @Operation(summary = "Get All Fee Structures Pageable")
    public Page<FeeStructureItem> getAllPageableFeeStructureItem(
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
        return  feeStructureItemService.findAllAndDeletedIsFalse(pageable, searchQuery);
    }

    @PatchMapping("/fee-structure-item/update/{feeStructureItemId}")
    @Operation(summary = "Update fee component")
    public FeeStructureItem update(@PathVariable long feeStructureItemId, @RequestBody CreateFeeStructureItem createFeeStructureItem){
        createFeeStructureItem.setId(feeStructureItemId);
        return feeStructureItemService.update(createFeeStructureItem);
    }

    @Operation(summary = "Activate/Deactivate Fee Structure")
    @GetMapping("/activate-fee-structure-item/{feeStructureItemId}/{status}")
    public FeeStructureItem activateFeeStructureItem(
            @PathVariable("feeStructureItemId") Long feeStructureItemId,
            @PathVariable("status") boolean status) {
        return feeStructureItemService.activateOrDeactivate(feeStructureItemId, status);
    }

    @DeleteMapping("/delete-fee-structure-item/{feeStructureItemId}")
    @Operation(summary = "Permanently Delete fee-structure-item")
    public void delete(@PathVariable long feeStructureItemId) {
        feeStructureItemService.delete(feeStructureItemId);
    }

    @DeleteMapping("/soft-delete-fee-structure-item/{feeStructureItemId}")
    @Operation(summary = "Soft Delete fee-structure-item")
    public void softDelete(@PathVariable long feeStructureItemId) {
        feeStructureItemService.pseudoDelete(feeStructureItemId);
    }
}
