package com.edupack.usermanager.accesscontrol.accessRoutes.dao;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.usermanager.accesscontrol.accessRoutes.model.SystemModule;
import org.springframework.stereotype.Repository;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.usermanager.accesscontrol.accessRoutes.dao
 * @DATE : 12/28/2024
 */
@Repository
public interface ModuleRepository extends BaseDao<SystemModule> {
    boolean existsByName(String name);
}
