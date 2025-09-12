package com.edupack.usermanager.accesscontrol.accessRoutes.api;

import com.edupack.usermanager.accesscontrol.accessRoutes.model.Route;
import com.edupack.usermanager.accesscontrol.accessRoutes.service.ModuleService;
import com.edupack.usermanager.accesscontrol.accessRoutes.service.RouteService;
import com.edupack.usermanager.accesscontrol.accessRoutes.service.command.CreateModule;
import com.edupack.usermanager.accesscontrol.accessRoutes.service.command.CreateRoute;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.usermanager.accesscontrol.api
 * @Date 01/12/2023
 */

@RestController
@RequestMapping("/v1/access-routes")
@Tag(name = "User Management")
public class RouteController {
    private final RouteService routeService;
    private final ModuleService moduleService;

    public RouteController(RouteService routeService, ModuleService moduleService) {
        this.routeService = routeService;
        this.moduleService = moduleService;
    }

    @PostMapping("/create-route")
    @Operation(summary = "Create Route")
    public Route createRoute(@RequestBody CreateRoute createRoute) {
        return routeService.create(createRoute);
    }

    @PostMapping("/create-modules")
    @Operation(summary = "Create Modules")
    public String createRoute(@RequestBody List<CreateModule> createModules) {
        return moduleService.createBatch(createModules);
    }
}
