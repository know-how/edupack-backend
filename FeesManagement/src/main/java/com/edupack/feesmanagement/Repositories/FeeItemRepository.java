package com.edupack.feesmanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.feesmanagement.Models.FeeItem;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FeeItemRepository extends BaseDao<FeeItem> {
    boolean existsByFeeCode(String code);
    boolean existsByFeeCodeAndIdIsNot(String code, Long id);
    boolean existsByFeeCodeIgnoreCaseAndDeletedFalse(String code);
    boolean existsByFeeCodeIgnoreCaseAndDeletedFalseAndIdIsNot(String code, Long id);
    List<FeeItem> findByDeletedFalseOrderByFeeCodeAsc();
}
