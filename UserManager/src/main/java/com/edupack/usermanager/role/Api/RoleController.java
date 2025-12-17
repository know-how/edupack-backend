package com.edupack.usermanager.role.Api;

import com.edupack.usermanager.accesscontrol.authorities.dao.AuthorityDao;
import com.edupack.usermanager.accesscontrol.authorities.model.Authority;
import com.edupack.usermanager.role.Models.Role;
import com.edupack.usermanager.role.services.RoleService;
import com.edupack.usermanager.role.services.commands.CreateRoleCommand;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;
    private final AuthorityDao authorityDao;

    @GetMapping
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    public ResponseEntity<List<Role>> getAllRoles() {
        return ResponseEntity.ok(roleService.findAll());
    }

    @GetMapping("/authorities")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    public ResponseEntity<List<Authority>> getAllAuthorities() {
        return ResponseEntity.ok(authorityDao.findAll());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    public ResponseEntity<Role> createRole(@RequestBody CreateRoleCommand command) {
        return ResponseEntity.ok(roleService.create(command));
    }
}
