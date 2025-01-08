package com.edupack.usermanager.accesscontrol.accessRoutes.dao;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.usermanager.accesscontrol.accessRoutes.model.Route;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.usermanager.accesscontrol.authorities.dao
 * @Date 01/12/2023
 */
public interface RouteRepository extends BaseDao<Route> {
    boolean existsByName(String name);
}
