package com.edupack.procurement.services;

import com.edupack.procurement.Model.ProcurementOrderVariation;
import com.edupack.procurement.services.commands.CreateVariationCommand;
import com.edupack.procurement.services.commands.DecisionCommand;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface VariationService {

    ProcurementOrderVariation create(Long orderId, CreateVariationCommand command);

    ProcurementOrderVariation approve(Long id, DecisionCommand command);

    ProcurementOrderVariation reject(Long id, DecisionCommand command);

    Page<ProcurementOrderVariation> findAll(Pageable pageable);

    List<ProcurementOrderVariation> findByOrder(Long orderId);
}
