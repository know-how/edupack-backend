package com.edupack.paymentplan.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.paymentplan.Model.PaymentPlanReversal;
import org.springframework.stereotype.Repository;

@Repository
public interface ReversalRepository extends BaseDao<PaymentPlanReversal> {
}
