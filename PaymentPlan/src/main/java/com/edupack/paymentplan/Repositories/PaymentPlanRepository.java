package com.edupack.paymentplan.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.paymentplan.Model.PaymentPlan;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentPlanRepository extends BaseDao<PaymentPlan> {

    Optional<PaymentPlan> findByPlanNumberIgnoreCase(String planNumber);

    List<PaymentPlan> findByAccountNumberOrderByIdDesc(String accountNumber);

    long countByAccountNumberAndPlanStatusIn(String accountNumber, Collection<String> planStatuses);

    List<PaymentPlan> findByPlanStatusOrderByIdDesc(String planStatus);

    List<PaymentPlan> findByPlanStatusAndEndDateBeforeOrderByIdAsc(String planStatus, LocalDate endDate);

    long countByPlanStatus(String planStatus);

    @Query("select count(p) from PaymentPlan p where p.planNumber like concat(:prefix, '%')")
    long countByPlanNumberStartingWith(@Param("prefix") String prefix);

    @Query("select coalesce(sum(p.debt), 0) from PaymentPlan p where p.deleted = false")
    BigDecimal sumDebt();
}
