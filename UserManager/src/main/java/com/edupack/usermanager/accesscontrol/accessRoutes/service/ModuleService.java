package com.edupack.usermanager.accesscontrol.accessRoutes.service;

import com.edupack.commons.service.DomainService;
import com.edupack.usermanager.accesscontrol.accessRoutes.model.SystemModule;
import com.edupack.usermanager.accesscontrol.accessRoutes.service.command.CreateModule;
import com.edupack.usermanager.accesscontrol.accessRoutes.service.command.CreateRoute;
import oracle.ucp.common.ConnectionSource;

import java.util.List;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.usermanager.accesscontrol.accessRoutes.service
 * @DATE : 12/28/2024
 */
public interface ModuleService extends DomainService<SystemModule, CreateModule, CreateModule> {
    String createBatch(List<CreateModule> modules);
}
