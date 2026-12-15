package com.edupack.vouchermanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.vouchermanagement.Model.VoucherClassification;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VoucherClassificationRepository extends BaseDao<VoucherClassification> {

    List<VoucherClassification> findByDeletedFalseOrderByTitleAsc();

    List<VoucherClassification> findByStatusIgnoreCaseAndDeletedFalseOrderByTitleAsc(String status);

    Optional<VoucherClassification> findByTitleIgnoreCaseAndDeletedFalse(String title);

    boolean existsByTitleIgnoreCaseAndDeletedFalse(String title);
}
