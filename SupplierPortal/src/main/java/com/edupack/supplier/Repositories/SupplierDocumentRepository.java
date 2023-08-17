package com.edupack.supplier.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.supplier.Models.Supplier;
import com.edupack.supplier.Models.SupplierDocument;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.supplier.Repositories
 * @Date 16/8/2023
 */
@Repository
public interface SupplierDocumentRepository extends BaseDao<SupplierDocument> {
    boolean existsByDocUrlAndSupplier(String doc_url, Supplier supplier);
    boolean existsByDocUrlAndSupplierAndIdIsNot(String doc_url, Supplier supplier, Long id);
}
