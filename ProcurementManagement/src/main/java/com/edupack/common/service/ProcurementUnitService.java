package com.edupack.common.service;

import com.edupack.common.Entity.ProcurementUnit;
import com.edupack.common.commands.CreateUnit;
import com.edupack.commons.service.DomainService;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.common.service
 * @Date 17/11/2022
 */
@Service
public interface ProcurementUnitService extends DomainService<ProcurementUnit, CreateUnit, CreateUnit> {
}
