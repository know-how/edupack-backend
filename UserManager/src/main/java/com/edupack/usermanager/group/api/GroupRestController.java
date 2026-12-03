package com.edupack.usermanager.group.api;

import com.edupack.usermanager.accesscontrol.accessRoutes.model.Route;
import com.edupack.usermanager.group.Models.UserGroup;
import com.edupack.usermanager.group.service.CreateGroupCommand;
import com.edupack.usermanager.group.service.GroupService;
import com.edupack.usermanager.group.service.UpdateGroupCommand;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

@RestController
@RequestMapping("/v1/groups")
@Tag(name = "User Management")
public class GroupRestController {

    private final GroupService groupService;

    public GroupRestController(GroupService groupService) {
        this.groupService = groupService;
    }

    @Operation(summary = "Get All Groups")
    @GetMapping("/all")
    public Collection<UserGroup> getAllGroupCredentials() {
        return groupService.findAllAndDeletedIsFalse();
    }

    @Operation(summary = "Get Paginated Groups")
    @GetMapping
    public Page<UserGroup> getPaginatedGroupCredentials(
            @PageableDefault(size = 20, sort = "name") Pageable pageable,
            @RequestParam(value = "search", required = false) String search) {
        return groupService.findAll(pageable, search);
    }

    @Operation(summary = "Get Group")
    @GetMapping("/get-group-by-id/{groupId}")
    public UserGroup getPaginatedGroupCredentials(
            @PathVariable("groupId") Long groupId) {
        return groupService.findById(groupId);
    }

    @Operation(summary = "Create Group")
    @PostMapping("/create-group")
    public UserGroup create(
            @RequestBody CreateGroupCommand createGroupCommand,
            Authentication authentication
            ) {
        return groupService.create(createGroupCommand);
    }

    @Operation(summary = "Update Group")
    @PutMapping("/update-group/{groupId}")
    public UserGroup update(
            @PathVariable("groupId") Long groupId,
            @RequestBody UpdateGroupCommand updateGroupCommand) {
        updateGroupCommand.setId(groupId);
        return groupService.update(updateGroupCommand);
    }

    @Operation(summary = "Activate/Deactivate Group")
    @GetMapping("/activate-group/{groupId}/{status}")
    public UserGroup activateGroup(
            @PathVariable("groupId") Long groupId,
            @PathVariable("status") boolean status) {
        return groupService.activateOrDeactivate(groupId, status);
    }

    @Operation(summary = "Get Group Routes")
    @GetMapping("/{groupId}/routes")
    public Collection<Route> getGroupRoutes(@PathVariable("groupId") Long groupId) {
        return groupService.findRoutes(groupId);
    }

    @Operation(summary = "Assign Routes to Group")
    @PutMapping("/{groupId}/routes")
    public UserGroup setGroupRoutes(
            @PathVariable("groupId") Long groupId,
            @RequestBody Collection<Long> routeIds) {
        return groupService.setRoutes(groupId, routeIds);
    }

    @Operation(summary = "Delete Group")
    @DeleteMapping("/delete-group/{groupId}")
    public void delete(@PathVariable("groupId") Long groupId) {
        groupService.pseudoDelete(groupId);
    }

}
