package com.edupack.finops.repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.finops.models.PaymentPlanRecord;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentPlanRecordRepository extends BaseDao<PaymentPlanRecord> {
    List<PaymentPlanRecord> findByDeletedFalseOrderByCreatedDateDesc();
}
