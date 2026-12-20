package com.edupack.tenancy;

import com.edupack.commons.tenancy.TenantContext;

import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.springframework.stereotype.Component;

@Component("instituteTenantResolver")
public class InstituteTenantResolver implements CurrentTenantIdentifierResolver<Long> {

    @Override
    public Long resolveCurrentTenantIdentifier() {
        return TenantContext.getInstituteId();
    }

    @Override
    public boolean validateExistingCurrentSessions() {
        return true;
    }
}

