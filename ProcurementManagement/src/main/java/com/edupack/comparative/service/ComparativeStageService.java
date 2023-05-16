package com.edupack.comparative.service;

import com.edupack.commons.jpa.commands.CreateStage;
import com.edupack.commons.service.DomainService;
import com.edupack.comparative.models.ProcurementComparativeStage;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.comparative.service
 * @Date 16/11/2022
 */
@Service
public interface ComparativeStageService extends DomainService<ProcurementComparativeStage, CreateStage, CreateStage> {
    /* Created by knowhow on 16/11/2022 */

}
 