package com.edupack.procurement.rfq.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.procurement.rfq.Models.ProcurementRfqLine;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.rfq.Repositories
 * @Date 30/7/2023
 */
@Repository
public interface ProcurementRfqLineRepository extends BaseDao<ProcurementRfqLine> {
    boolean headerAndRequisition(Long header,Long requisition);
}
