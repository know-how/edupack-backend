package com.edupack.paymentplan.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.paymentplan.Model.PaymentPlanAction;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActionRepository extends BaseDao<PaymentPlanAction> {

    List<PaymentPlanAction> findByPlanIdOrderByIdDesc(Long planId);
}
