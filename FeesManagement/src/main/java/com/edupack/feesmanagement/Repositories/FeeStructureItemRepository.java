package com.edupack.feesmanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.feesmanagement.Models.FeeStructureItem;
import org.springframework.stereotype.Repository;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.feesmanagement.Repositories
 * @DATE : 06/24/2025
 */
@Repository
public interface FeeStructureItemRepository extends BaseDao<FeeStructureItem> {
    boolean existsByFeeItem_IdAndFeeStructure_Id(Long feeItemId, Long feeStructureId);
    boolean existsByFeeItem_IdAndFeeStructure_IdAndIdIsNot(Long feeItemId, Long feeStructureId, Long structureId);
}
