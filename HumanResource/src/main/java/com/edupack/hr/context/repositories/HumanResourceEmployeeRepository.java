package com.edupack.hr.context.repositories;

import com.edupack.hr.context.models.HumanResourceEmployee;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.com.edupac.Repositories
 * @Date 5/11/2022
 */
@Repository
public interface HumanResourceEmployeeRepository extends BaseDao<HumanResourceEmployee> {
    Optional<HumanResourceEmployee> findByEmail(String email);

    Optional<HumanResourceEmployee> findByPhoneNumber(String phoneNumber);

    Optional<HumanResourceEmployee> findByEcnumber(String ecnumber);

    boolean existsByEmail(String email);
}
