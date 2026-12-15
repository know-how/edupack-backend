package com.edupack.paymentplan.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.paymentplan.Model.PaymentPlanConfig;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ConfigRepository extends BaseDao<PaymentPlanConfig> {

    Optional<PaymentPlanConfig> findFirstByOrderByIdAsc();
}
