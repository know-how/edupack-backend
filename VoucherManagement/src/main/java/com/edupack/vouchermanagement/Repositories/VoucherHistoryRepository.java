package com.edupack.vouchermanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.vouchermanagement.Model.VoucherHistory;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VoucherHistoryRepository extends BaseDao<VoucherHistory> {

    List<VoucherHistory> findByVoucherIdOrderByIdAsc(Long voucherId);

    List<VoucherHistory> findByVoucherIdOrderByIdDesc(Long voucherId);

    long countByVoucherId(Long voucherId);
}
