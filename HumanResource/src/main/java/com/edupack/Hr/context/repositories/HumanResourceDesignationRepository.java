package com.edupack.Hr.context.repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.Hr.context.models.HumanResourceDesignation;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.context.repositories
 * @Date 14/11/2022
 */
@Repository
public interface HumanResourceDesignationRepository extends BaseDao<HumanResourceDesignation> {
    boolean existsByTitle(String title);
    boolean existsByTitleAndIdIsNot(String title, long id);
}
