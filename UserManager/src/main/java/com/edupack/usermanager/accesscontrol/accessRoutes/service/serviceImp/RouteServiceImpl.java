package com.edupack.usermanager.accesscontrol.accessRoutes.service.serviceImp;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.usermanager.accesscontrol.accessRoutes.dao.RouteRepository;
import com.edupack.usermanager.accesscontrol.accessRoutes.model.Route;
import com.edupack.usermanager.accesscontrol.accessRoutes.service.RouteService;
import com.edupack.usermanager.accesscontrol.accessRoutes.service.command.CreateRoute;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

import static com.edupack.commons.validations.Validations.validate;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.usermanager.accesscontrol.authorities.service.serviceImp
 * @Date 01/12/2023
 */
@Service
@Slf4j
public class RouteServiceImpl extends DomainServiceImpl<Route, CreateRoute,CreateRoute> implements
        RouteService {

    private final RouteRepository routeRepository;

    public RouteServiceImpl(RouteRepository routeRepository) {
        super(routeRepository);
        this.routeRepository = routeRepository;
    }

    @Override
    public Route create(CreateRoute createRoute) {
        try{
            validate(createRoute);
//            if (routeRepository.existsByCodeOrName(createProject.getCode(), createProject.getName())) {
//                throw new InvalidRequestException("Route already exist");
//            }
//
            val route = Route.fromCommand(createRoute);
//
//            return projectsDetailsRepository.save(project);
            System.out.println(createRoute);
            return routeRepository.save(route);
        }catch (Exception ex){
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    public Route update(CreateRoute createRoute) {
        return null;
    }

    @Override
    protected Class<Route> getEntityClass() {
        return null;
    }
}
