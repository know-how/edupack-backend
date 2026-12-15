package com.edupack.vouchermanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.vouchermanagement.Model.Voucher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface VoucherRepository extends BaseDao<Voucher> {

    Page<Voucher> findByStatus(String status, Pageable pageable);

    Page<Voucher> findByStatusAndDeletedFalse(String status, Pageable pageable);

    List<Voucher> findByStageId(Long stageId);

    List<Voucher> findByStagePriorityOrderByIdAsc(Integer priority);

    List<Voucher> findByVoucherNumber(String voucherNumber);

    List<Voucher> findByOrderNo(Long orderNo);

    long countByStatus(String status);

    long countByStatusAndDeletedFalse(String status);

    long countByDeletedFalse();

    long countByVoucherNumberStartingWith(String prefix);

    @Query("select coalesce(sum(v.voucherAmount), 0) from Voucher v where v.status = :status")
    BigDecimal sumVoucherAmountByStatus(@Param("status") String status);
}
