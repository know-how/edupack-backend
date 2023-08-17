package com.edupack.projects.Repositories;

import com.edupack.projects.Models.ProjectsDetails;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupac.Repositories
 * @Date 22/7/2023
 */
@Repository
public interface ProjectsDetailsRepository extends BaseDao<ProjectsDetails> {
    boolean existsByCodeOrName(String name, String code);
    boolean existsByCodeAndIdIsNot(String code, long id);
}
