package com.edupack.common.service;

import com.edupack.common.Entity.ProcurementCategory;
import com.edupack.common.commands.CreateProcurementCategory;
import com.edupack.commons.service.DomainService;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.common.service.serviceImpl
 * @Date 17/11/2022
 */
@Service
public interface ProcurementCategoryService extends DomainService<ProcurementCategory, CreateProcurementCategory, CreateProcurementCategory> {
}
