package com.edupack.parameters.edupackaccount.context;

import com.edupack.commons.service.DomainService;

/**
 * @author Knowledge Kwaramba
 * @created 24/09/2022 - 08:54
 * @project edupack-gateway
 */
public interface SchoolAccountService extends DomainService<SchoolAccount, CreateSchoolAccountCommand,
        UpdateSchoolAccountCommand> {
}
