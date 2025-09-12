package com.edupack.Hr.context.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.Hr.context.Models.HumanResourceSection;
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
public interface HumanResourceSectionRepository extends BaseDao<HumanResourceSection> {

    boolean existsByNameAndCode(String name, String code);

    boolean existsByNameAndIdIsNot(String name, long id);

    Optional<HumanResourceSection> findByCode(String code);

    Collection<HumanResourceSection> findBySubDepartment_Id(Long subDepartmentId);
}
