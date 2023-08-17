package com.edupack.procurement.rfq.services;

import com.edupack.commons.service.DomainService;
import com.edupack.procurement.rfq.Models.ProcurementRfqLine;
import com.edupack.procurement.rfq.services.commands.CreateRfqLine;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.rfq.services
 * @Date 30/7/2023
 */
@Service
public interface ProcurementRfqLineService extends DomainService<ProcurementRfqLine, CreateRfqLine,CreateRfqLine> {
    boolean existsLine(long header, long requisition);
    Optional<ProcurementRfqLine> rfqLine(long id);
}
