package com.edupack.vouchermanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.vouchermanagement.Model.VoucherBankChange;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VoucherBankChangeRepository extends BaseDao<VoucherBankChange> {

    List<VoucherBankChange> findByVoucherIdOrderByIdDesc(Long voucherId);

    List<VoucherBankChange> findByStatusOrderByIdDesc(String status);

    List<VoucherBankChange> findByStatusIgnoreCaseAndDeletedFalseOrderByIdDesc(String status);

    long countByStatus(String status);
}
