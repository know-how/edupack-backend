package com.edupack.usermanager.accesscontrol.accessRoutes.service;

import com.edupack.commons.service.DomainService;
import com.edupack.usermanager.accesscontrol.accessRoutes.model.Route;
import com.edupack.usermanager.accesscontrol.accessRoutes.service.command.CreateRoute;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.usermanager.accesscontrol.authorities.service
 * @Date 01/12/2023
 */
public interface RouteService extends DomainService<Route, CreateRoute,CreateRoute> {
}
