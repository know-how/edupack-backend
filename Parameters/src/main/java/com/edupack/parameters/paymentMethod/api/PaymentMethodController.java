package com.edupack.parameters.paymentMethod.api;

import com.edupack.parameters.bank.context.Bank;
import com.edupack.parameters.bank.context.BankDao;
import com.edupack.parameters.paymentMethod.Models.PaymentMethod;
import com.edupack.parameters.paymentMethod.services.PaymentMethodService;
import com.edupack.parameters.paymentMethod.services.commands.CreatePaymentMethod;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.parameters.paymentMethod.api
 * @DATE : 06/28/2025
 */
@RestController
@Tag(name = "System Settings")
@RequestMapping("/v1/settings/bank")
@AllArgsConstructor
public class PaymentMethodController {
    private final PaymentMethodService paymentMethodService;
    private final BankDao bankDao;

    private PaymentMethod enrich(PaymentMethod method) {
        if (method != null && method.getBankId() != null) {
            bankDao.findById(method.getBankId()).ifPresent(bank -> {
                method.setBankName(bank.getName());
                method.setBankCode(bank.getCode());
            });
        }
        return method;
    }

    @PostMapping("/create-payment-method")
    @Operation(summary = "Create Payment method")
    public PaymentMethod createPaymentMethod(@RequestBody CreatePaymentMethod createPaymentMethod) {
        return enrich(paymentMethodService.create(createPaymentMethod));
    }

    @PutMapping("/update-payment-method/{paymentMethodId}")
    @Operation(summary = "Update PaymentMethod")
    public PaymentMethod updatePayroll(@RequestBody CreatePaymentMethod updatePaymentMethod, @PathVariable Long paymentMethodId) {
        updatePaymentMethod.setId(paymentMethodId);
        return enrich(paymentMethodService.update(updatePaymentMethod));
    }

    @GetMapping("/all-payment-method")
    @Operation(summary = "Get All Leave Type")
    public Collection<PaymentMethod> getAllLeaveTypes() {
        Collection<PaymentMethod> methods = paymentMethodService.findAllAndDeletedIsFalse();
        methods.forEach(this::enrich);
        return methods;
    }

    @GetMapping("/all-payment-methods-pageable")
    @Operation(summary = "Get All Leave Types Pageable")
    public Page<PaymentMethod> getAllPageableTypes(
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
        Page<PaymentMethod> result = paymentMethodService.findAllAndDeletedIsFalse(pageable, searchQuery);
        result.getContent().forEach(this::enrich);
        return result;
    }

    @Operation(summary = "Activate/Deactivate Human Resource Leave Type")
    @GetMapping("/activate-payment-method/{paymentMethodId}/{status}")
    public PaymentMethod activateLeaveType(
            @PathVariable("paymentMethodId") Long paymentMethodId,
            @PathVariable("status") boolean status) {
        return paymentMethodService.activateOrDeactivate(paymentMethodId, status);
    }

    @GetMapping("/get-payment-method-by-id/{paymentMethodId}")
    @Operation(summary = "Get PaymentMethod by id")
    public PaymentMethod getLeaveType(@PathVariable Long paymentMethodId) {
        return enrich(paymentMethodService.findById(paymentMethodId));
    }

    @DeleteMapping("/delete-payment-method/{paymentMethodId}")
    @Operation(summary = "Permanently Delete payment-method")
    public void delete(@PathVariable long paymentMethodId) {
        paymentMethodService.delete(paymentMethodId);
    }

    @DeleteMapping("/soft-delete-payment-method/{paymentMethodId}")
    @Operation(summary = "Soft Delete leave type by id")
    public void softDelete(@PathVariable Long paymentMethodId){
        paymentMethodService.pseudoDelete(paymentMethodId);
    }

}



