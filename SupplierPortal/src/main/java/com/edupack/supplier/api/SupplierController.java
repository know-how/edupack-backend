package com.edupack.supplier.api;

import com.edupack.supplier.Models.Supplier;
import com.edupack.supplier.Models.SupplierQuotation;
import com.edupack.supplier.Services.SupplierQuotationService;
import com.edupack.supplier.Services.SupplierService;
import com.edupack.supplier.Services.commands.CreateSupplier;
import com.edupack.supplier.Services.commands.CreateSupplierQuotation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

@RestController
@Tag(name = "Supplier Portal")
@RequestMapping("/v1/suppliers")
public class SupplierController {

    private final SupplierService supplierService;
    private final SupplierQuotationService quotationService;

    public SupplierController(SupplierService supplierService, SupplierQuotationService quotationService) {
        this.supplierService = supplierService;
        this.quotationService = quotationService;
    }

    @GetMapping("/all")
    @Operation(summary = "List suppliers")
    public Collection<Supplier> all() {
        return supplierService.findAll();
    }

    @PostMapping
    @Operation(summary = "Create supplier")
    public Supplier create(@RequestBody CreateSupplier command) {
        return supplierService.create(command);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update supplier")
    public Supplier update(@PathVariable long id, @RequestBody CreateSupplier command) {
        command.setId(id);
        return supplierService.update(command);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete supplier")
    public void delete(@PathVariable long id) {
        supplierService.delete(id);
    }

    @GetMapping("/quotations")
    @Operation(summary = "List supplier quotations")
    public Collection<SupplierQuotation> quotations() {
        return quotationService.findAll();
    }

    @PostMapping("/quotations")
    @Operation(summary = "Create supplier quotation")
    public SupplierQuotation createQuotation(@RequestBody CreateSupplierQuotation command) {
        return quotationService.create(command);
    }

    @PutMapping("/quotations/{id}")
    @Operation(summary = "Update supplier quotation")
    public SupplierQuotation updateQuotation(@PathVariable long id,
                                             @RequestBody CreateSupplierQuotation command) {
        command.setId(id);
        return quotationService.update(command);
    }

    @DeleteMapping("/quotations/{id}")
    @Operation(summary = "Delete supplier quotation")
    public void deleteQuotation(@PathVariable long id) {
        quotationService.delete(id);
    }
}
