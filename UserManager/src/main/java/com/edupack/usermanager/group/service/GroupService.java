package com.edupack.usermanager.group.service;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.usermanager.accesscontrol.accessRoutes.dao.RouteRepository;
import com.edupack.usermanager.accesscontrol.accessRoutes.model.Route;
import com.edupack.usermanager.group.Repositories.GroupRepository;
import com.edupack.usermanager.group.Models.UserGroup;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;

@Service
@Transactional
@Slf4j
public class GroupService extends DomainServiceImpl<UserGroup, CreateGroupCommand, UpdateGroupCommand> {

    private final GroupRepository groupRepository;
    private final RouteRepository routeRepository;

    public GroupService(GroupRepository groupRepository, RouteRepository routeRepository) {
        super(groupRepository);
        this.groupRepository = groupRepository;
        this.routeRepository = routeRepository;
    }

    @Override
//    @PreAuthorize("hasAuthority('USERMANAGER:POST:/v1/groups/create-group')")
    public UserGroup create(CreateGroupCommand createDto) {

//        validate(createDto);

        if (groupRepository.existsByName(createDto.getName())) {
            throw new InvalidRequestException("Group with same already exist");
        }

        val group = UserGroup.fromCommand(createDto);

        group.setRoute(resolveRoutes(createDto.getRouteIds()));

        return groupRepository.save(group);

    }

    @Override
//    @PreAuthorize("hasAuthority('USERMANAGER:PUT:/v1/groups/update-group/{groupId}')")
    public UserGroup update(UpdateGroupCommand updateDto) {

//        validate(updateDto);

        groupRepository.findByName(updateDto.getName())
                .filter(group -> group.getId() != updateDto.getId())
                .ifPresent(group -> {
                    throw new InvalidRequestException("Group with same name already exist");
                });

        val group = findById(updateDto.getId());

        group.setName(updateDto.getName());
        if (updateDto.getRouteIds() != null) {
            group.setRoute(resolveRoutes(updateDto.getRouteIds()));
        }

        return groupRepository.save(group);
    }

    public Collection<Route> findRoutes(long groupId) {
        return new ArrayList<>(findById(groupId).getRoute());
    }

    public UserGroup setRoutes(long groupId, Collection<Long> routeIds) {
        val group = findById(groupId);
        group.setRoute(resolveRoutes(routeIds));
        return groupRepository.save(group);
    }

    private List<Route> resolveRoutes(Collection<Long> routeIds) {
        if (routeIds == null || routeIds.isEmpty()) {
            return new ArrayList<>();
        }
        val distinctIds = new HashSet<>(routeIds);
        val routes = routeRepository.findAllById(distinctIds);
        if (routes.size() != distinctIds.size()) {
            throw new InvalidRequestException("One or more routes were not found");
        }
        return new ArrayList<>(routes);
    }

    @Override
//    @PreAuthorize("hasAuthority('USERMANAGER:DELETE:/v1/groups/delete-group/{groupId}')")
    public void delete(long id) {
        super.delete(id);
    }

    @Override
    protected Class<UserGroup> getEntityClass() {
        return UserGroup.class;
    }
}
