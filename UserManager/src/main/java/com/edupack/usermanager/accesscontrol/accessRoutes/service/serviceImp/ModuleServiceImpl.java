package com.edupack.usermanager.accesscontrol.accessRoutes.service.serviceImp;

import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.usermanager.accesscontrol.accessRoutes.dao.ModuleRepository;
import com.edupack.usermanager.accesscontrol.accessRoutes.dao.RouteRepository;
import com.edupack.usermanager.accesscontrol.accessRoutes.model.Route;
import com.edupack.usermanager.accesscontrol.accessRoutes.model.SystemModule;
import com.edupack.usermanager.accesscontrol.accessRoutes.service.ModuleService;
import com.edupack.usermanager.accesscontrol.accessRoutes.service.command.CreateModule;
import com.edupack.usermanager.accesscontrol.accessRoutes.service.command.CreateRoute;
import lombok.val;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.usermanager.accesscontrol.accessRoutes.service.serviceImp
 * @DATE : 12/28/2024
 */
@Service
public class ModuleServiceImpl extends DomainServiceImpl<SystemModule, CreateModule,CreateModule> implements
        ModuleService {

    private final ModuleRepository moduleRepository;
    private final RouteRepository routeRepository;

    public ModuleServiceImpl(ModuleRepository moduleRepository, RouteRepository routeRepository) {
        super(moduleRepository);
        this.moduleRepository = moduleRepository;
        this.routeRepository = routeRepository;
    }

    @Override
    protected Class<SystemModule> getEntityClass() {
        return null;
    }

    @Override
    public SystemModule create(CreateModule createModule) {
        return null;
    }

    @Override
    public SystemModule update(CreateModule createModule) {
        return null;
    }

    @Override
    public String createBatch(List<CreateModule> createModules) {
        try{
            for (CreateModule createModule : createModules) {
                if(!moduleRepository.existsByName(createModule.getName())){
                    val module = SystemModule.fromCommand(createModule);
                    val savedModule =moduleRepository.save(module);

                    for (CreateRoute createRoute : createModule.getRoutes()){
                        if(!moduleRepository.existsByName(createRoute.getName())){
                            val route = Route.fromCommand(createRoute);
                            route.setSystemModule(savedModule);
                            routeRepository.save(route);
                        }
                    }
                }

            }
            return "Successfully created modules";
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}
