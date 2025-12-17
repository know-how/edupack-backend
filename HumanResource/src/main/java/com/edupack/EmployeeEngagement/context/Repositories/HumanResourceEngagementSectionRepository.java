package com.edupack.EmployeeEngagement.context.Repositories;

import com.edupack.EmployeeEngagement.context.Models.HumanResourceEngagementSection;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.EmployeeEngagement.context.Repositories
 * @DATE : 09/20/2025-21:13
 */
@Repository
public interface HumanResourceEngagementSectionRepository extends BaseDao<HumanResourceEngagementSection> {
    boolean existsByName(String name);
    boolean existsByNameAndIdIsNot(String name, Long id);
}
