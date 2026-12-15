package com.edupack.procurement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.procurement.Model.ProcurementBudgetAllocation;

import java.util.List;

public interface ProcurementBudgetAllocationRepository extends BaseDao<ProcurementBudgetAllocation> {

    List<ProcurementBudgetAllocation> findByDepartmentIdOrderByIdDesc(Long departmentId);

    List<ProcurementBudgetAllocation> findByRequisitionLineIdOrderByIdDesc(Long requisitionLineId);
}
