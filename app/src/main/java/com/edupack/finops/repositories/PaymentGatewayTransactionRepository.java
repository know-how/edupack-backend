package com.edupack.finops.repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.finops.models.PaymentGatewayTransaction;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentGatewayTransactionRepository extends BaseDao<PaymentGatewayTransaction> {
    List<PaymentGatewayTransaction> findByDeletedFalseOrderByCreatedDateDesc();
}
