package com.edupack.paymentplan.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.paymentplan.Model.PaymentPlanTariff;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TariffRepository extends BaseDao<PaymentPlanTariff> {

    Optional<PaymentPlanTariff> findByTariffCodeIgnoreCase(String tariffCode);

    boolean existsByTariffCodeIgnoreCase(String tariffCode);
}
