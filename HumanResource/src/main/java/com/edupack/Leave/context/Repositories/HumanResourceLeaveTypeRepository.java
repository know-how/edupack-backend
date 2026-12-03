package com.edupack.Leave.context.Repositories;

import com.edupack.Leave.context.Models.HumanResourceLeaveType;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Leave.context.Repositories
 * @DATE : 05/22/2025
 */
@Repository
public interface HumanResourceLeaveTypeRepository extends BaseDao<HumanResourceLeaveType> {
    boolean existsByName(String name);
    boolean existsByNameAndIdIsNot(String name, Long id);
}
