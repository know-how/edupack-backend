package com.edupack.Hr.context.Repositories;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.context.repositories
 * @Date 15/11/2022
 */

import com.edupack.commons.jpa.BaseDao;
import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Hr.context.Models.HumanResourceEmployeeDependant;
import org.springframework.stereotype.Repository;

import java.util.Collection;

@Repository
public interface HumanResourceEmployeeDependantRepository extends BaseDao<HumanResourceEmployeeDependant> {
    boolean existsByFullnameAndNationalId(String fullName, String nationalId);
    boolean existsByFullnameAndIdIsNot(String fullName, long id);

    Collection<HumanResourceEmployeeDependant> findByEmployee(HumanResourceEmployee employee);
}
