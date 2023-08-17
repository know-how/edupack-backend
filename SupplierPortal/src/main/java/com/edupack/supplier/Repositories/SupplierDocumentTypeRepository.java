package com.edupack.supplier.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.supplier.Models.SupplierDocumentType;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.supplier.Repositories
 * @Date 16/8/2023
 */
@Repository
public interface SupplierDocumentTypeRepository extends BaseDao<SupplierDocumentType> {
    boolean existsByName(String name);
    boolean existsByNameAndIdIsNot(String name, long id);
}
