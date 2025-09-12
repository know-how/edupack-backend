package com.edupack.feesmanagement.api;

import com.edupack.feesmanagement.Models.FeeItem;
import com.edupack.feesmanagement.services.FeeItemService;
import com.edupack.feesmanagement.services.commands.CreateFeeItem;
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
 * @DATE : 04/28/2025
 */
@RestController
@Tag(name = "Fees Management")
@RequestMapping("/v1/fees-management")
public class FeeItemController {
    private final FeeItemService feeItemService;
    public FeeItemController(FeeItemService feeItemService) {
        this.feeItemService = feeItemService;
    }

    @PostMapping("/fee-item/create")
    @Operation(summary ="Create fee-item")
    public FeeItem createFeeItem(@RequestBody CreateFeeItem createFeeItem) {
        return feeItemService.create(createFeeItem);
    }

    @GetMapping("/fee-item/all")
    @Operation(summary ="Get all fee-item")
    public Collection<FeeItem> getFeeItem(){
        return feeItemService.findAll();
    }

    @GetMapping("/get-fee-item-by-id/{feeItemId}")
    @Operation(summary = "Get Fee item by id")
    public FeeItem getFeeItem(@PathVariable Long feeItemId) {
        return feeItemService.findById(feeItemId);
    }

    @GetMapping("/all-fee-items-pageable")
    @Operation(summary = "Get All Fee Items Pageable")
    public Page<FeeItem> getAllPageableFeeItem(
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
        return  feeItemService.findAllAndDeletedIsFalse(pageable, searchQuery);
    }

    @PatchMapping("/fee-item/update/{feeItemId}")
    @Operation(summary = "Update fee component")
    public FeeItem update(@PathVariable long feeItemId, @RequestBody CreateFeeItem createFeeItem){
        createFeeItem.setId(feeItemId);
        return feeItemService.update(createFeeItem);
    }

    @Operation(summary = "Activate/Deactivate Fee Item")
    @GetMapping("/activate-fee-item/{feeItemId}/{status}")
    public FeeItem activateFeeItem(
            @PathVariable("feeItemId") Long feeItemId,
            @PathVariable("status") boolean status) {
        return feeItemService.activateOrDeactivate(feeItemId, status);
    }

    @DeleteMapping("/delete-fee-item/{feeItemId}")
    @Operation(summary = "Permanently Delete fee-item")
    public void delete(@PathVariable long feeItemId) {
        feeItemService.delete(feeItemId);
    }

    @DeleteMapping("/soft-delete-fee-item/{feeItemId}")
    @Operation(summary = "Soft Delete fee-item")
    public void softDelete(@PathVariable long feeItemId) {
        feeItemService.pseudoDelete(feeItemId);
    }
}
