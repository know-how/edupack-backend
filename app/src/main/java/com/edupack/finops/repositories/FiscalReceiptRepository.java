package com.edupack.finops.repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.finops.models.FiscalReceipt;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FiscalReceiptRepository extends BaseDao<FiscalReceipt> {
    List<FiscalReceipt> findByDeletedFalseOrderByCreatedDateDesc();
}
