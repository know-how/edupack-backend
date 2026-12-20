package com.edupack.feesmanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.feesmanagement.Models.FeeStructureItem;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FeeStructureItemRepository extends BaseDao<FeeStructureItem> {
    boolean existsByFeeItem_IdAndFeeStructure_Id(Long feeItemId, Long feeStructureId);
    boolean existsByFeeItem_IdAndFeeStructure_IdAndDeletedFalse(Long feeItemId, Long feeStructureId);
    boolean existsByFeeItem_IdAndFeeStructure_IdAndDeletedFalseAndIdIsNot(Long feeItemId, Long feeStructureId, Long id);
    List<FeeStructureItem> findByFeeStructure_IdAndDeletedFalseOrderBySortOrderAscIdAsc(Long feeStructureId);
    long countByFeeItem_IdAndDeletedFalse(Long feeItemId);
}
