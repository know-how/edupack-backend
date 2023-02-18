package com.edupack.parameters.institute.context;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.commons.service.DomainService;
import com.edupack.parameters.edupackaccount.context.SchoolAccount;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.parameters.institute.context
 * @Date 9/11/2022
 */
@Repository
public interface InstituteRepository extends BaseDao<Institute> {
    /* Created by knowhow on 9/11/2022 */

    boolean existsByNameAndEmail(String name, String email);

    Optional<Institute> findByEmail(String email);
}
 