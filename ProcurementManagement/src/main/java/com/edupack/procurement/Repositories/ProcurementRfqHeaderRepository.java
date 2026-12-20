package com.edupack.procurement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.procurement.Model.ProcurementRfqHeader;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface ProcurementRfqHeaderRepository extends BaseDao<ProcurementRfqHeader> {

    Page<ProcurementRfqHeader> findByDeletedFalse(Pageable pageable);

    Page<ProcurementRfqHeader> findByStatusAndDeletedFalse(String status, Pageable pageable);

    List<ProcurementRfqHeader> findByStatusAndDeletedFalseOrderByIdDesc(String status);

    Optional<ProcurementRfqHeader> findByRfqNumber(String rfqNumber);

    boolean existsByRfqNumber(String rfqNumber);

    long countByRfqNumberStartingWith(String prefix);

    boolean existsByStage_IdAndDeletedFalse(Long stageId);
}
