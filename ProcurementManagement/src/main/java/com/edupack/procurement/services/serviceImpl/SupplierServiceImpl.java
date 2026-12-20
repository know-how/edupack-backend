package com.edupack.procurement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.procurement.Model.ProcurementSupplier;
import com.edupack.procurement.Model.ProcurementSupplierDocument;
import com.edupack.procurement.Repositories.ProcurementComparativeScheduleRepository;
import com.edupack.procurement.Repositories.ProcurementOrderHeaderRepository;
import com.edupack.procurement.Repositories.ProcurementRfqResponseRepository;
import com.edupack.procurement.Repositories.ProcurementSupplierDocumentRepository;
import com.edupack.procurement.Repositories.ProcurementSupplierRepository;
import com.edupack.procurement.services.SupplierService;
import com.edupack.procurement.services.commands.AddSupplierDocumentCommand;
import com.edupack.procurement.services.commands.CreateSupplierCommand;
import com.edupack.procurement.services.commands.UpdateSupplierCommand;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service("procurementSupplierService")
@RequiredArgsConstructor
@Transactional
public class SupplierServiceImpl implements SupplierService {

    private static final String STATUS_ACTIVE = "ACTIVE";

    private final ProcurementSupplierRepository supplierRepository;
    private final ProcurementSupplierDocumentRepository supplierDocumentRepository;
    private final ProcurementOrderHeaderRepository orderHeaderRepository;
    private final ProcurementRfqResponseRepository rfqResponseRepository;
    private final ProcurementComparativeScheduleRepository comparativeScheduleRepository;

    @Override
    public ProcurementSupplier create(CreateSupplierCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Supplier payload is required");
        }
        String name = requiredText(command.name(), "Supplier name");
        if (supplierRepository.existsByNameIgnoreCaseAndDeletedFalse(name)) {
            throw new InvalidRequestException("A supplier named " + name + " already exists");
        }

        ProcurementSupplier supplier = new ProcurementSupplier();
        supplier.setName(name);
        supplier.setPhoneNumber(trimToNull(command.phoneNumber()));
        supplier.setEmail(trimToNull(command.email()));
        supplier.setAddress(trimToNull(command.address()));
        supplier.setStatus(defaultStatus(command.status()));
        return supplierRepository.save(supplier);
    }

    @Override
    public ProcurementSupplier update(Long id, UpdateSupplierCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Supplier update payload is required");
        }
        ProcurementSupplier supplier = requireSupplier(id);
        String name = requiredText(command.name(), "Supplier name");
        supplierRepository.findByNameIgnoreCaseAndDeletedFalse(name)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new InvalidRequestException("A supplier named " + name + " already exists");
                });

        supplier.setName(name);
        supplier.setPhoneNumber(trimToNull(command.phoneNumber()));
        supplier.setEmail(trimToNull(command.email()));
        supplier.setAddress(trimToNull(command.address()));
        if (StringUtils.hasText(command.status())) {
            supplier.setStatus(command.status().trim());
        }
        return supplierRepository.save(supplier);
    }

    @Override
    public void delete(Long id) {
        ProcurementSupplier supplier = requireSupplier(id);
        List<String> references = new java.util.ArrayList<>();
        if (!orderHeaderRepository.findBySupplierIdOrderByIdDesc(id).isEmpty()) references.add("purchase orders");
        if (!rfqResponseRepository.findBySupplierIdOrderByIdDesc(id).isEmpty()) references.add("RFQ responses");
        if (!comparativeScheduleRepository.findBySupplierIdOrderByIdDesc(id).isEmpty()) references.add("comparative schedules");
        if (supplierDocumentRepository.countBySupplierIdAndDeletedFalse(id) > 0) references.add("documents");
        if (!references.isEmpty()) {
            throw new InvalidRequestException("Supplier " + supplier.getName()
                    + " cannot be deleted because it is referenced by " + String.join(", ", references));
        }
        supplier.setDeleted(true);
        supplier.setActive(false);
        supplierRepository.save(supplier);
    }

    @Override
    @Transactional(readOnly = true)
    public ProcurementSupplier findById(Long id) {
        return requireSupplier(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProcurementSupplier> findAll(Pageable pageable) {
        return supplierRepository.findByDeletedFalse(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProcurementSupplier> findAll() {
        return supplierRepository.findByDeletedFalseOrderByNameAsc();
    }

    @Override
    public ProcurementSupplierDocument addDocument(Long supplierId, AddSupplierDocumentCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Supplier document payload is required");
        }
        ProcurementSupplier supplier = requireSupplier(supplierId);
        ProcurementSupplierDocument document = new ProcurementSupplierDocument();
        document.setSupplier(supplier);
        document.setDocumentType(requiredText(command.documentType(), "Document type"));
        document.setDocumentUrl(trimToNull(command.documentUrl()));
        document.setValidUntil(command.validUntil());
        return supplierDocumentRepository.save(document);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProcurementSupplierDocument> findDocuments(Long supplierId) {
        requireSupplier(supplierId);
        return supplierDocumentRepository.findBySupplierIdAndDeletedFalseOrderByIdDesc(supplierId);
    }

    private ProcurementSupplier requireSupplier(Long id) {
        ProcurementSupplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Supplier not found with id: " + id));
        if (supplier.isDeleted()) {
            throw new RecordNotFoundException("Supplier not found with id: " + id);
        }
        return supplier;
    }

    private String defaultStatus(String status) {
        return StringUtils.hasText(status) ? status.trim() : STATUS_ACTIVE;
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String requiredText(String value, String field) {
        if (!StringUtils.hasText(value)) {
            throw new InvalidRequestException(field + " is required");
        }
        return value.trim();
    }
}
