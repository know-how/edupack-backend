package com.edupack.usermanager.accesscontrol.api;

import com.edupack.usermanager.accesscontrol.accessRoutes.service.ModulePermissionSyncService;
import com.edupack.usermanager.accesscontrol.accessRoutes.service.ModulePermissionSyncService.ModuleRoutes;
import com.edupack.usermanager.accesscontrol.accessRoutes.service.ModulePermissionSyncService.RouteFunction;
import com.edupack.usermanager.accesscontrol.accessRoutes.service.ModulePermissionSyncService.SyncResult;
import com.edupack.usermanager.accesscontrol.groupuser.UserGroupCommand;
import com.edupack.usermanager.accesscontrol.groupuser.UserGroupService;
import com.edupack.usermanager.group.Models.UserGroup;
import com.edupack.usermanager.user.model.User;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collection;
import java.util.List;

@RestController
@RequestMapping("/v1/access-control")
@Tag(name = "User Management")
public class AccessControlRestController {

    private final ModulePermissionSyncService permissionCatalogue;
    private final UserGroupService userGroupService;

    public AccessControlRestController(ModulePermissionSyncService permissionCatalogue,
                                       UserGroupService userGroupService) {
        this.permissionCatalogue = permissionCatalogue;
        this.userGroupService = userGroupService;
    }

    @GetMapping("/functions")
    @Operation(summary = "Get the API routes assigned to the current user")
    public List<RouteFunction> getFunctions(Authentication authentication) {
        return permissionCatalogue.routes(authentication);
    }

    @GetMapping("/routes/tree")
    @Operation(summary = "Get the routes grouped by module for group creation")
    public List<ModuleRoutes> getRouteCatalogue(Authentication authentication) {
        return permissionCatalogue.routeCatalogue(authentication);
    }

    @PostMapping("/modules/sync")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    @Operation(summary = "Sync modules and routes from the live API surface")
    public SyncResult syncModulePermissions() {
        return permissionCatalogue.sync();
    }

    @PatchMapping("/assign-user-groups")
    @Operation(summary = "Assign one or more groups to a user")
    public User assignUserGroups(@RequestBody UserGroupCommand userGroupCommand) {
        return userGroupService.assignGroups(userGroupCommand);
    }

    @GetMapping("/user-groups/{userId}")
    @Operation(summary = "Get the groups assigned to a user")
    public Collection<UserGroup> getUserGroups(@PathVariable long userId) {
        return userGroupService.findGroups(userId);
    }
}
