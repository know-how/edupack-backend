package com.edupack.procurement.orders.service;

import com.edupack.commons.jpa.commands.CreateStage;
import com.edupack.commons.service.DomainService;
import com.edupack.procurement.orders.models.ProcurementOrderStage;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.orders.service
 * @Date 16/11/2022
 */
@Service
public interface OrderStageService extends DomainService<ProcurementOrderStage, CreateStage, CreateStage> {
    /* Created by knowhow on 16/11/2022 */
}
 