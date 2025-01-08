package com.edupack.Hr.context.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.Hr.context.Models.HumanResourceDesignation;
import org.springframework.stereotype.Repository;

import java.util.Optional;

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

    Optional<HumanResourceDesignation> findByTitle(String title);
}
