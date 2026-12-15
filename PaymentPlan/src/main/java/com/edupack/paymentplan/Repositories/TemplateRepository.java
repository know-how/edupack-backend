package com.edupack.paymentplan.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.paymentplan.Model.PaymentPlanMessageTemplate;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TemplateRepository extends BaseDao<PaymentPlanMessageTemplate> {

    Optional<PaymentPlanMessageTemplate> findFirstByOrderByIdAsc();
}
