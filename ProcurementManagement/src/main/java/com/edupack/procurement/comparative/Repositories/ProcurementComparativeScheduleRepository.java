package com.edupack.procurement.comparative.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.procurement.comparative.Models.ProcurementComparativeSchedule;
import com.edupack.procurement.rfq.Models.ProcurementRfqHeader;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.comparative.repositories
 * @Date 15/8/2023
 */
@Repository
public interface ProcurementComparativeScheduleRepository extends BaseDao<ProcurementComparativeSchedule> {
    /* Created by knowhow on 15/8/2023 */
    boolean existsByHeader(ProcurementRfqHeader header);
}
 