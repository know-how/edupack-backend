package com.edupack.usermanager.role.services;

import com.edupack.usermanager.role.Models.Role;
import com.edupack.usermanager.role.services.commands.CreateRoleCommand;
import java.util.List;
import java.util.Optional;

public interface RoleService {
    List<Role> findAll();

    Optional<Role> findByName(String name);

    Role save(Role role);

    Role create(CreateRoleCommand command);
}
