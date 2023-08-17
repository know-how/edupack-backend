package com.edupack.procurement.utilities.service;

import com.edupack.procurement.utilities.Entity.ProcurementConfiguration;
import com.edupack.procurement.utilities.commands.CreateProcuremnetConfiguration;
import com.edupack.commons.service.DomainService;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.common.service
 * @Date 17/11/2022
 */
@Service
public interface ProcurementConfigurationService extends DomainService<ProcurementConfiguration, CreateProcuremnetConfiguration, CreateProcuremnetConfiguration> {
}
