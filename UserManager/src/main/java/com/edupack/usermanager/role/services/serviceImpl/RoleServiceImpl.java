package com.edupack.usermanager.role.services.serviceImpl;

import com.edupack.usermanager.accesscontrol.authorities.dao.AuthorityDao;
import com.edupack.usermanager.accesscontrol.authorities.model.Authority;
import com.edupack.usermanager.role.Models.Role;
import com.edupack.usermanager.role.Repositories.RoleRepository;
import com.edupack.usermanager.role.services.RoleService;
import com.edupack.usermanager.role.services.commands.CreateRoleCommand;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final AuthorityDao authorityDao;

    @Override
    public List<Role> findAll() {
        return roleRepository.findAll();
    }

    @Override
    public Optional<Role> findByName(String name) {
        return roleRepository.findByName(name);
    }

    @Override
    public Role save(Role role) {
        return roleRepository.save(role);
    }

    @Override
    public Role create(CreateRoleCommand command) {
        Role role = Role.fromCommand(command);
        if (command.getAuthorityIds() != null) {
            List<Authority> authorities = authorityDao.findAllById(command.getAuthorityIds());
            authorities.forEach(role::addAuthority);
        }
        return roleRepository.save(role);
    }
}
