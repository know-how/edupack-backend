package com.edupack.supplier.Services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.supplier.Models.SupplierQuotation;
import com.edupack.supplier.Repositories.SupplierQuotationRepository;
import com.edupack.supplier.Services.SupplierQuotationService;
import com.edupack.supplier.Services.SupplierService;
import com.edupack.supplier.Services.commands.CreateSupplierQuotation;
import lombok.val;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.supplier.Services.serviceImpl
 * @Date 10/10/2023
 */
@Service
public class SupplierQuotationServiceImpl extends DomainServiceImpl<SupplierQuotation, CreateSupplierQuotation,CreateSupplierQuotation> implements
        SupplierQuotationService {
    private final SupplierQuotationRepository supplierQuotationRepository;
    private final SupplierService supplierService;

    public SupplierQuotationServiceImpl(SupplierQuotationRepository supplierQuotationRepository, SupplierService supplierService) {
        super(supplierQuotationRepository);
        this.supplierQuotationRepository = supplierQuotationRepository;
        this.supplierService = supplierService;
    }

    @Override
    public SupplierQuotation create(CreateSupplierQuotation createSupplierQuotation) {
        try{
            val supplier = supplierService.findById(createSupplierQuotation.getSupplier());
            if (supplierQuotationRepository.existsByHeaderAndSupplier(createSupplierQuotation.getHeader(),supplier)){
                throw new InvalidRequestException("Quotation already sent");
            }
            val quotation = SupplierQuotation.fromCommand(createSupplierQuotation);
            quotation.setSupplier(supplier);
            return supplierQuotationRepository.save(quotation);
        }catch (Exception ex){
            throw new InvalidRequestException("Quotation Already exists");
        }
    }

    @Override
    public SupplierQuotation update(CreateSupplierQuotation createSupplierQuotation) {
        try{
            val supplier = supplierService.findById(createSupplierQuotation.getSupplier());
            val quotation = findById(createSupplierQuotation.getId());
            quotation.setSupplier(supplier);
            return supplierQuotationRepository.save(quotation);
        }catch (Exception ex){
            throw new InvalidRequestException("Error updating quotation");
        }
    }

    @Override
    protected Class<SupplierQuotation> getEntityClass() {
        return null;
    }

    @Override
    public List<SupplierQuotation> getQuotationsByIds(List<Long> id) {
        try{
            return supplierQuotationRepository.findByIdIn(id);
        }catch (Exception ex){
            throw new InvalidRequestException("Error occurred trying to get quotations");
        }
    }
}
