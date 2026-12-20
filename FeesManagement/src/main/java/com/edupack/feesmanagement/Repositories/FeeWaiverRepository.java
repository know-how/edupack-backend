package com.edupack.feesmanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.feesmanagement.Models.FeeWaiver;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FeeWaiverRepository extends BaseDao<FeeWaiver> {
    List<FeeWaiver> findByDeletedFalseOrderByCreatedDateDesc();
    List<FeeWaiver> findByStudent_IdAndDeletedFalseOrderByCreatedDateDesc(Long studentId);
    long countByFeeStructureItem_IdAndDeletedFalse(Long feeStructureItemId);
}
