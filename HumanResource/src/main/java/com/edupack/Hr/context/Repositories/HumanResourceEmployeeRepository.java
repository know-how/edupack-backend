package com.edupack.Hr.context.Repositories;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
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
    Optional<HumanResourceEmployee> findByNationalId(String national_id);

    List<HumanResourceEmployee> findAllByDeletedIsFalseAndActiveIsTrue();

    boolean existsByEmail(String email);

    List<HumanResourceEmployee> findAllByIdIn(Collection<Long> ids);
}
