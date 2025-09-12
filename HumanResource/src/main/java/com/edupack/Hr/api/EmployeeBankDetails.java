package com.edupack.Hr.api;

import com.edupack.Hr.context.Models.HumanResourceEmployeeBank;
import com.edupack.Hr.context.services.commands.CreateEmployeeBankDetailes;
import com.edupack.Hr.context.services.HumanResourceEmployeeBankService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.ApiControllers
 * @Date 15/11/2022
 */
@RestController
@Tag(name = "Human Resource Employee Bank Details")
@RequestMapping("/v1/hr")
public class EmployeeBankDetails {
    private final HumanResourceEmployeeBankService humanResourceEmployeeBankService;

    public EmployeeBankDetails(HumanResourceEmployeeBankService humanResourceEmployeeBankService) {
        this.humanResourceEmployeeBankService = humanResourceEmployeeBankService;
    }

    @PostMapping("/employee-bank/create")
    @Operation(summary = "Create Employee Bank Details")
    public HumanResourceEmployeeBank createBank(@RequestBody CreateEmployeeBankDetailes createEmployeeBankDetailes) {
        return humanResourceEmployeeBankService.create(createEmployeeBankDetailes);
    }

    @PutMapping("/update-employee-bank/{bankId}")
    @Operation(summary = "Update Employee Bank Details")
    public HumanResourceEmployeeBank updateBank(@RequestBody CreateEmployeeBankDetailes updateBankContext, @PathVariable long bankId) {
        updateBankContext.setId(bankId);
        return humanResourceEmployeeBankService.update(updateBankContext);
    }

    @GetMapping("/all-employee-bank-details")
    @Operation(summary = "Get All Employees Bank Details")
    public Collection<HumanResourceEmployeeBank> getAllEmployeesBankDetails() {
        return humanResourceEmployeeBankService.findAll();
    }

    @GetMapping("/all-employee-bank-details-pageable")
    @Operation(summary = "Get All Employees Bank Details Pageable")
    public Page<HumanResourceEmployeeBank> getAllEmployeesBankDetailsPageable(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String searchQuery,
            @RequestParam(defaultValue = "id,asc") String[] sort ) {
        Sort sorting = Sort.by(Sort.Direction.fromString(sort[1]), sort[0]);
        if (sort.length > 2) { // Handle multiple sort fields if needed, though usually one is enough for simple cases
            for (int i = 2; i < sort.length; i += 2) {
                sorting = sorting.and(Sort.by(Sort.Direction.fromString(sort[i+1]), sort[i]));
            }
        }
        Pageable pageable = PageRequest.of(page, size, sorting);
        return humanResourceEmployeeBankService.findAllAndDeletedIsFalse(pageable,searchQuery);
    }

    @GetMapping("/get-by-id-employee-bank/{bankId}")
    @Operation(summary = "Get Employee Bank by ID")
    public HumanResourceEmployeeBank getBankById(@PathVariable long bankId) {
        return humanResourceEmployeeBankService.findById(bankId);
    }

    @DeleteMapping("/delete-employee-bank/{bankId}")
    @Operation(summary = "Permanently Delete Employee Bank")
    public void delete(@PathVariable long bankId) {
        humanResourceEmployeeBankService.delete(bankId);
    }

    @DeleteMapping("/soft-delete-employee-bank/{bankId}")
    @Operation(summary = "Soft Delete Employee Bank")
    public void softDelete(@PathVariable long bankId) {
        humanResourceEmployeeBankService.pseudoDelete(bankId);
    }
}