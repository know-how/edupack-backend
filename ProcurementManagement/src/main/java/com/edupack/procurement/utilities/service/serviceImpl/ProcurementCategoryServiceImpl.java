package com.edupack.procurement.utilities.service.serviceImpl;

import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.procurement.utilities.Entity.ProcurementCategory;
import com.edupack.procurement.utilities.commands.CreateProcurementCategory;
import com.edupack.procurement.utilities.repository.ProcurementCategoryRepository;
import com.edupack.procurement.utilities.service.ProcurementCategoryService;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.common.service.serviceImpl
 * @Date 17/11/2022
 */
@Service

public class ProcurementCategoryServiceImpl extends DomainServiceImpl<ProcurementCategory, CreateProcurementCategory,CreateProcurementCategory> implements
        ProcurementCategoryService {
    /* Created by knowhow on 17/11/2022 */

    private final ProcurementCategoryRepository procurementCategoryRepository;

    public ProcurementCategoryServiceImpl(ProcurementCategoryRepository procurementCategoryRepository) {
        super(procurementCategoryRepository);
        this.procurementCategoryRepository = procurementCategoryRepository;
    }

    @Override
    public ProcurementCategory create(CreateProcurementCategory createProcurementCategory) {
        return null;
    }

    @Override
    public ProcurementCategory update(CreateProcurementCategory createProcurementCategory) {
        return null;
    }

    @Override
    protected Class<ProcurementCategory> getEntityClass() {
        return null;
    }
}
 