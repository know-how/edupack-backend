package com.edupack.supplier.Services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.supplier.Models.Supplier;
import com.edupack.supplier.Repositories.SupplierRepository;
import com.edupack.supplier.Services.SupplierService;
import com.edupack.supplier.Services.commands.CreateSupplier;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

//import static com.edupack.commons.validations.Validations.validate;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.supplier.Services.serviceImpl
 * @Date 16/8/2023
 */
@Slf4j
@Service
public class SupplierServiceImpl extends DomainServiceImpl<Supplier, CreateSupplier,CreateSupplier> implements
        SupplierService {
    /* Created by knowhow on 16/8/2023 */

    private final SupplierRepository supplierRepository;

    public SupplierServiceImpl(SupplierRepository supplierRepository) {
        super(supplierRepository);
        this.supplierRepository = supplierRepository;
    }

    @Override
    public Supplier create(CreateSupplier createSupplier) {
        try {
            if(supplierRepository.existsByEmailAndPhoneNumber(createSupplier.getEmail(),createSupplier.getPhoneNumber())){
                throw new InvalidRequestException("Supplier with that record exist");
            }
            val supplier = Supplier.fromCommand(createSupplier);
            return supplierRepository.save(supplier);
        }catch (Exception ex){
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    public Supplier update(CreateSupplier createSupplier) {
        try{
//            validate(createSupplier);
            if (supplierRepository.existsByNameAndIdIsNot(createSupplier.getName(),createSupplier.getId())) {
                throw new InvalidRequestException("Supplier with that record exist");
            }
            val supplier = findById(createSupplier.getId());
            supplier.update(createSupplier);
            return supplierRepository.save(supplier);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    protected Class<Supplier> getEntityClass() {
        return null;
    }
}
 