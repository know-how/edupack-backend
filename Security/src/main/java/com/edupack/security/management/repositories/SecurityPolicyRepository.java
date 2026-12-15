package com.edupack.security.management.repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.security.management.models.SecurityPolicy;
import org.springframework.stereotype.Repository;

@Repository
public interface SecurityPolicyRepository extends BaseDao<SecurityPolicy> {
}
