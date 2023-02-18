package com.edupack.common.service;

import com.edupack.common.Entity.ProcurementConfiguration;
import com.edupack.common.commands.CreateProcuremnetConfiguration;
import com.edupack.commons.service.DomainService;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.common.service
 * @Date 17/11/2022
 */
@Service
public interface ProcurementConfigurationService extends DomainService<ProcurementConfiguration, CreateProcuremnetConfiguration, CreateProcuremnetConfiguration> {
}
