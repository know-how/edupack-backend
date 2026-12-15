package com.edupack.paymentplan.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.paymentplan.Model.PaymentPlanPayment;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface PaymentRepository extends BaseDao<PaymentPlanPayment> {

    List<PaymentPlanPayment> findByPlanIdOrderByDatePaidAsc(Long planId);

    boolean existsByReceiptNumber(String receiptNumber);

    @Query("select coalesce(sum(p.amount), 0) from PaymentPlanPayment p where p.status = :status")
    BigDecimal sumAmountByStatus(@Param("status") String status);

    @Query("select coalesce(sum(p.amount), 0) from PaymentPlanPayment p "
            + "where p.plan.id = :planId and p.status = :status")
    BigDecimal sumAmountByPlanIdAndStatus(@Param("planId") Long planId,
                                          @Param("status") String status);
}
