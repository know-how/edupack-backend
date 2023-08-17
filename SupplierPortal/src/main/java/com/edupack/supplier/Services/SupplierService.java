package com.edupack.supplier.Services;

import com.edupack.commons.service.DomainService;
import com.edupack.supplier.Models.Supplier;
import com.edupack.supplier.Services.commands.CreateSupplier;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.supplier.Services
 * @Date 16/8/2023
 */
@Service
public interface SupplierService extends DomainService<Supplier, CreateSupplier,CreateSupplier> {

}
