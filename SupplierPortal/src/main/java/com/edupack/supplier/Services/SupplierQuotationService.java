package com.edupack.supplier.Services;

import com.edupack.commons.service.DomainService;
import com.edupack.supplier.Models.SupplierQuotation;
import com.edupack.supplier.Services.commands.CreateSupplierQuotation;

import java.util.List;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.supplier.Services.serviceImpl
 * @Date 10/10/2023
 */
public interface SupplierQuotationService extends DomainService<SupplierQuotation, CreateSupplierQuotation,CreateSupplierQuotation> {
    List<SupplierQuotation> getQuotationsByIds(List<Long> id);
}
