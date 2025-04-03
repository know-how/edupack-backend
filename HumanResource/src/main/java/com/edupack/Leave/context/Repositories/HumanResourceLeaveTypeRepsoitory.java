package com.edupack.Leave.context.Repositories;

import com.edupack.Leave.context.Models.HumanResourceLeaveType;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Leave.context.Repositories
 * @Date 15/09/2023
 */
@Repository
public interface HumanResourceLeaveTypeRepsoitory extends BaseDao<HumanResourceLeaveType> {
    boolean existsByName(String name);
    boolean existsByNameAndIdIsNot(String name, Long id);
}
