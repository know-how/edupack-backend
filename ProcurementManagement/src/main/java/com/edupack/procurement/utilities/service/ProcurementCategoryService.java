package com.edupack.procurement.utilities.service;

import com.edupack.procurement.utilities.Entity.ProcurementCategory;
import com.edupack.procurement.utilities.commands.CreateProcurementCategory;
import com.edupack.commons.service.DomainService;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.common.service.serviceImpl
 * @Date 17/11/2022
 */
@Service
public interface ProcurementCategoryService extends DomainService<ProcurementCategory, CreateProcurementCategory, CreateProcurementCategory> {
}
