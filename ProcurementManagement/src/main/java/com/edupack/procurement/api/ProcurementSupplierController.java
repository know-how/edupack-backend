package com.edupack.procurement.api;

import com.edupack.procurement.Model.ProcurementSupplier;
import com.edupack.procurement.Model.ProcurementSupplierDocument;
import com.edupack.procurement.services.SupplierService;
import com.edupack.procurement.services.commands.AddSupplierDocumentCommand;
import com.edupack.procurement.services.commands.CreateSupplierCommand;
import com.edupack.procurement.services.commands.UpdateSupplierCommand;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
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

import java.util.List;

@RestController
@Tag(name = "Procurement")
@RequestMapping("/v1/procurement")
@RequiredArgsConstructor
public class ProcurementSupplierController {

    private final SupplierService supplierService;

    @GetMapping("/suppliers")
    @Operation(summary = "List suppliers (pageable)")
    public Page<ProcurementSupplier> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,asc") String[] sort) {
        return supplierService.findAll(PageableSupport.build(page, size, sort));
    }

    @GetMapping("/suppliers/{id}")
    @Operation(summary = "Get a supplier")
    public ProcurementSupplier findById(@PathVariable Long id) {
        return supplierService.findById(id);
    }

    @PostMapping("/suppliers")
    @Operation(summary = "Create a supplier")
    public ResponseEntity<ProcurementSupplier> create(@RequestBody CreateSupplierCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED).body(supplierService.create(command));
    }

    @PutMapping("/suppliers/{id}")
    @Operation(summary = "Update a supplier")
    public ProcurementSupplier update(@PathVariable Long id,
                                      @RequestBody UpdateSupplierCommand command) {
        return supplierService.update(id, command);
    }

    @DeleteMapping("/suppliers/{id}")
    @Operation(summary = "Soft delete a supplier")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        supplierService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/suppliers/{id}/documents")
    @Operation(summary = "Attach a document to a supplier")
    public ResponseEntity<ProcurementSupplierDocument> addDocument(
            @PathVariable Long id,
            @RequestBody AddSupplierDocumentCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(supplierService.addDocument(id, command));
    }

    @GetMapping("/suppliers/{id}/documents")
    @Operation(summary = "List supplier documents")
    public List<ProcurementSupplierDocument> findDocuments(@PathVariable Long id) {
        return supplierService.findDocuments(id);
    }
}
