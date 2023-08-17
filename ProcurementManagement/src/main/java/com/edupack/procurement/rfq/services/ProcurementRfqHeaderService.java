package com.edupack.procurement.rfq.services;

import com.edupack.commons.service.DomainService;
import com.edupack.procurement.rfq.Models.ProcurementRfqHeader;
import com.edupack.procurement.rfq.services.commands.CreateRfqHeader;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.rfq.services
 * @Date 30/7/2023
 */
@Service
public interface ProcurementRfqHeaderService extends DomainService<ProcurementRfqHeader, CreateRfqHeader,CreateRfqHeader> {
}
