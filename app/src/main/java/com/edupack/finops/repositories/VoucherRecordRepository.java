package com.edupack.finops.repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.finops.models.VoucherRecord;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VoucherRecordRepository extends BaseDao<VoucherRecord> {
    List<VoucherRecord> findByDeletedFalseOrderByCreatedDateDesc();
}
