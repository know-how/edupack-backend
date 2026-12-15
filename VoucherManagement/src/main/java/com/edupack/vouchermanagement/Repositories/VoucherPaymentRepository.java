package com.edupack.vouchermanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.vouchermanagement.Model.VoucherPayment;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface VoucherPaymentRepository extends BaseDao<VoucherPayment> {

    List<VoucherPayment> findByVoucherIdOrderByIdDesc(Long voucherId);

    long countByVoucherId(Long voucherId);

    @Query("select coalesce(sum(p.amount), 0) from VoucherPayment p")
    BigDecimal sumPayments();
}
