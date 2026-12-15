package com.edupack.procurement.services;

import com.edupack.procurement.Model.ProcurementSupplier;
import com.edupack.procurement.Model.ProcurementSupplierDocument;
import com.edupack.procurement.services.commands.AddSupplierDocumentCommand;
import com.edupack.procurement.services.commands.CreateSupplierCommand;
import com.edupack.procurement.services.commands.UpdateSupplierCommand;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface SupplierService {

    ProcurementSupplier create(CreateSupplierCommand command);

    ProcurementSupplier update(Long id, UpdateSupplierCommand command);

    void delete(Long id);

    ProcurementSupplier findById(Long id);

    Page<ProcurementSupplier> findAll(Pageable pageable);

    List<ProcurementSupplier> findAll();

    ProcurementSupplierDocument addDocument(Long supplierId, AddSupplierDocumentCommand command);

    List<ProcurementSupplierDocument> findDocuments(Long supplierId);
}
