package com.edupack.supplier.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.supplier.Models.Supplier;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.supplier.Repositories
 * @Date 16/8/2023
 */
@Repository
public interface SupplierRepository extends BaseDao<Supplier> {
    boolean existsByEmailAndPhoneNumber(String email,String phoneNumber);
    boolean existsByNameAndIdIsNot(String name,Long id);
}
