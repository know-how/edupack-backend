package com.edupack.supplier.Services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.supplier.Models.SupplierDocumentType;
import com.edupack.supplier.Repositories.SupplierDocumentTypeRepository;
import com.edupack.supplier.Services.SupplierDocumentTypeService;
import com.edupack.supplier.Services.commands.CreateSupplierDocumentType;
import lombok.extern.slf4j.Slf4j;
import lombok.val;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.supplier.Services.serviceImpl
 * @Date 16/8/2023
 */
@Slf4j
public class SupplierDocumentTypeServiceImpl extends DomainServiceImpl<SupplierDocumentType, CreateSupplierDocumentType,CreateSupplierDocumentType> implements
        SupplierDocumentTypeService {
    /* Created by knowhow on 16/8/2023 */

    private final SupplierDocumentTypeRepository supplierDocumentTypeRepository;

    public SupplierDocumentTypeServiceImpl(SupplierDocumentTypeRepository supplierDocumentTypeRepository) {
        super(supplierDocumentTypeRepository);
        this.supplierDocumentTypeRepository = supplierDocumentTypeRepository;
    }

    @Override
    public SupplierDocumentType create(CreateSupplierDocumentType createSupplierDocumentType) {
        try{
            if(supplierDocumentTypeRepository.existsByName(createSupplierDocumentType.getName())){
                throw new InvalidRequestException("Attachment Type already exists");
            }
            val document_type = SupplierDocumentType.fromCommand(createSupplierDocumentType);
            return supplierDocumentTypeRepository.save(document_type);
        }catch (Exception ex){
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    public SupplierDocumentType update(CreateSupplierDocumentType createSupplierDocumentType) {
        try{
            if(supplierDocumentTypeRepository.existsByNameAndIdIsNot(createSupplierDocumentType.getName(),createSupplierDocumentType.getId())){
                throw new InvalidRequestException("Attachment Type with that name already exists");
            }
            val document_type = findById(createSupplierDocumentType.getId());
            document_type.update(createSupplierDocumentType);
            return supplierDocumentTypeRepository.save(document_type);
        }catch (Exception ex){
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    protected Class<SupplierDocumentType> getEntityClass() {
        return null;
    }
}
 