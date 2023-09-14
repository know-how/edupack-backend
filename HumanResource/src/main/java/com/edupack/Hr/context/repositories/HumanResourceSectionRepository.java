package com.edupack.Hr.context.repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.Hr.context.models.HumanResourceSection;
import org.springframework.stereotype.Repository;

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
}
