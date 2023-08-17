package com.edupack.procurement.comparative.service;

import com.edupack.commons.service.DomainService;
import com.edupack.procurement.comparative.models.ProcurementComparativeSchedule;
import com.edupack.procurement.comparative.service.commads.CreateComparativeSchedule;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.comparative.service
 * @Date 15/8/2023
 */
@Service
public interface ProcurementComparativeScheduleService extends DomainService<ProcurementComparativeSchedule, CreateComparativeSchedule, CreateComparativeSchedule>{
}
