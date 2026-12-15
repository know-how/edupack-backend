package com.edupack.procurement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.procurement.Model.ProcurementBudgetBalance;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ProcurementBudgetBalanceRepository extends BaseDao<ProcurementBudgetBalance> {

    Optional<ProcurementBudgetBalance> findByDepartmentId(Long departmentId);

    boolean existsByDepartmentId(Long departmentId);

    List<ProcurementBudgetBalance> findAllByOrderByDepartmentIdAsc();

    @Query("select coalesce(sum(b.balance), 0) from ProcurementBudgetBalance b")
    BigDecimal sumBalance();
}
