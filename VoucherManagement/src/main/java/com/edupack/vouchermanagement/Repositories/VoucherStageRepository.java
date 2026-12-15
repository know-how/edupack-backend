package com.edupack.vouchermanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.vouchermanagement.Model.VoucherStage;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VoucherStageRepository extends BaseDao<VoucherStage> {

    List<VoucherStage> findByDeletedFalseOrderByPriorityAsc();

    Optional<VoucherStage> findFirstByDeletedFalseOrderByPriorityAscIdAsc();

    Optional<VoucherStage> findByNameIgnoreCaseAndDeletedFalse(String name);

    boolean existsByNameIgnoreCaseAndDeletedFalse(String name);
}
