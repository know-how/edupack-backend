package com.edupack.paymentplan.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.paymentplan.Model.PaymentPlanInstallment;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface InstallmentRepository extends BaseDao<PaymentPlanInstallment> {

    List<PaymentPlanInstallment> findByPlanIdOrderByInstallmentNumberAsc(Long planId);

    @Modifying(flushAutomatically = true)
    @Query("delete from PaymentPlanInstallment i where i.plan.id = :planId")
    void deleteByPlanId(@Param("planId") Long planId);

    @Query("select coalesce(sum(i.amountDue), 0) from PaymentPlanInstallment i "
            + "where i.dueDate between :startDate and :endDate")
    BigDecimal sumAmountDueBetween(@Param("startDate") LocalDate startDate,
                                   @Param("endDate") LocalDate endDate);

    @Query("select coalesce(sum(i.amountPaid), 0) from PaymentPlanInstallment i "
            + "where i.dueDate between :startDate and :endDate")
    BigDecimal sumAmountPaidBetween(@Param("startDate") LocalDate startDate,
                                    @Param("endDate") LocalDate endDate);
}
