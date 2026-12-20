package com.edupack.feesmanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.feesmanagement.Models.Discount;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DiscountRepository extends BaseDao<Discount> {
    List<Discount> findByDeletedFalseOrderByCodeAsc();
    boolean existsByCodeIgnoreCaseAndDeletedFalse(String code);
    boolean existsByCodeIgnoreCaseAndDeletedFalseAndIdIsNot(String code, Long id);
    long countByFeeItems_IdAndDeletedFalse(Long feeItemId);
}
