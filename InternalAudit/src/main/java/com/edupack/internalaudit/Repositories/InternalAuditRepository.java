package com.edupack.internalaudit.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.internalaudit.Models.InternalAudit;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.internalaudit.Repositories
 * @Date 29/09/2023
 */
@Repository
public interface InternalAuditRepository extends BaseDao<InternalAudit> {
}
