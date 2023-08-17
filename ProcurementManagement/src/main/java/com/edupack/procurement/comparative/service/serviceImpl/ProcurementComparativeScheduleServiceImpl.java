package com.edupack.procurement.comparative.service.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.procurement.comparative.models.ProcurementComparativeSchedule;
import com.edupack.procurement.comparative.repositories.ProcurementComparativeScheduleRepository;
import com.edupack.procurement.comparative.service.ProcurementComparativeScheduleService;
import com.edupack.procurement.comparative.service.commads.CreateComparativeSchedule;
import lombok.extern.slf4j.Slf4j;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.comparative.service.serviceImpl
 * @Date 15/8/2023
 */
@Slf4j
public class ProcurementComparativeScheduleServiceImpl extends DomainServiceImpl<ProcurementComparativeSchedule,CreateComparativeSchedule, CreateComparativeSchedule> implements
        ProcurementComparativeScheduleService {
    /* Created by knowhow on 15/8/2023 */

    private final ProcurementComparativeScheduleRepository procurementComparativeScheduleRepository;

    public ProcurementComparativeScheduleServiceImpl(ProcurementComparativeScheduleRepository procurementComparativeScheduleRepository) {
        super(procurementComparativeScheduleRepository);
        this.procurementComparativeScheduleRepository = procurementComparativeScheduleRepository;
    }

    @Override
    public ProcurementComparativeSchedule create(CreateComparativeSchedule createComparativeSchedule) {
        try{
            return null;
        }catch (Exception ex){
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    public ProcurementComparativeSchedule update(CreateComparativeSchedule createComparativeSchedule) {
        return null;
    }

    @Override
    protected Class<ProcurementComparativeSchedule> getEntityClass() {
        return null;
    }
}
 