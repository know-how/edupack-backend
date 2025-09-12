package com.edupack.Hr.context.Repositories;

import com.edupack.Hr.context.Models.HumanResourceSubDepartment;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Optional;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.com.edupac.Repositories
 * @Date 5/11/2022
 */
@Repository
public interface HumanResourceSubDepartmentRepository extends BaseDao<HumanResourceSubDepartment> {

    boolean existsByNameAndCode(String name, String code);

    boolean  existsByNameAndIdIsNot(String name, long id);

    Optional<HumanResourceSubDepartment> findByCode(String code);

    Collection<HumanResourceSubDepartment> findByDepartment_Id(Long departmentId);
}
