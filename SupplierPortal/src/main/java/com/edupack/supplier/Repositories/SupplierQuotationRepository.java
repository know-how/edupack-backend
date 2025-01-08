package com.edupack.supplier.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.supplier.Models.Supplier;
import com.edupack.supplier.Models.SupplierQuotation;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.supplier.Repositories
 * @Date 10/10/2023
 */
@Repository
public interface SupplierQuotationRepository extends BaseDao<SupplierQuotation> {
    boolean existsByHeaderAndSupplier(Long header, Supplier supplier);

    List<SupplierQuotation> findByIdIn(List<Long> ids);
}
