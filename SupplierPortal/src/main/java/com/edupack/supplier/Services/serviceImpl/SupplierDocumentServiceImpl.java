package com.edupack.supplier.Services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.supplier.Models.Supplier;
import com.edupack.supplier.Models.SupplierDocument;
import com.edupack.supplier.Repositories.SupplierDocumentRepository;
import com.edupack.supplier.Services.SupplierDocumentService;
import com.edupack.supplier.Services.SupplierService;
import com.edupack.supplier.Services.commands.CreateSupplierDocument;
import lombok.extern.slf4j.Slf4j;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.supplier.Services.serviceImpl
 * @Date 16/8/2023
 */
@Slf4j
public class SupplierDocumentServiceImpl extends DomainServiceImpl<SupplierDocument, CreateSupplierDocument,CreateSupplierDocument> implements
        SupplierDocumentService {
    /* Created by knowhow on 16/8/2023 */

    private final SupplierDocumentRepository supplierDocumentRepository;
    private final SupplierService supplierService;

    public SupplierDocumentServiceImpl(SupplierDocumentRepository supplierDocumentRepository, SupplierService supplierService) {
        super(supplierDocumentRepository);
        this.supplierDocumentRepository = supplierDocumentRepository;
        this.supplierService = supplierService;
    }

    @Override
    public SupplierDocument create(CreateSupplierDocument createSupplierDocument) {
        try{
            Supplier supplier = supplierService.findById(createSupplierDocument.getSupplier());
            if(supplierDocumentRepository.existsByDocUrlAndSupplier(createSupplierDocument.getDocUrl(),supplier)){
                throw new InvalidRequestException("Supplier document already exists");
            }
            return null;
        }catch (Exception ex){
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    public SupplierDocument update(CreateSupplierDocument createSupplierDocument) {
        try{
            Supplier supplier = supplierService.findById(createSupplierDocument.getSupplier());
            if(supplierDocumentRepository.existsByDocUrlAndSupplierAndIdIsNot(createSupplierDocument.getDocUrl(),supplier,createSupplierDocument.getId())){

            }
            return null;
        }catch (Exception ex){
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    protected Class<SupplierDocument> getEntityClass() {
        return null;
    }
}
 