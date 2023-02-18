package com.edupack.Recruitment.context.repositories;

import com.edupack.Recruitment.context.models.RecruitmentJobCategory;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.repositories
 * @Date 15/11/2022
 */
@Repository
public interface RecruitmentJobCategoryRepository extends BaseDao<RecruitmentJobCategory> {
    boolean existsByCategoryAndIdIsNot(String category, long id);
    boolean existsByCategory(String category);
}
