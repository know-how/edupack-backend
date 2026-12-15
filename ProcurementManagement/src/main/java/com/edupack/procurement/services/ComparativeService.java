package com.edupack.procurement.services;

import com.edupack.procurement.Model.ProcurementComparativeSchedule;
import com.edupack.procurement.Model.ProcurementOrderHeader;
import com.edupack.procurement.services.commands.CreateComparativeCommand;

import java.util.List;

public interface ComparativeService {

    List<ProcurementComparativeSchedule> findByRfq(Long rfqId);

    ProcurementComparativeSchedule recordComparative(Long rfqLineId, CreateComparativeCommand command);

    ProcurementComparativeSchedule recommend(Long id);

    ProcurementOrderHeader award(Long id);
}
