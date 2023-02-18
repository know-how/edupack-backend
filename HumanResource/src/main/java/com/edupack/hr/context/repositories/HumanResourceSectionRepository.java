package com.edupack.hr.context.repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.hr.context.models.HumanResourceSection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.Repositories
 * @Date 5/11/2022
 */
@Repository
public interface HumanResourceSectionRepository extends BaseDao<HumanResourceSection> {

    boolean existsByNameAndCodeAndSubDepartment(String name, String code, long subDepartment);

    boolean existsByNameAndIdIsNot(String name, long id);
}
