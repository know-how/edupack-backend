package com.edupack.usermanager.role.services;

import com.edupack.usermanager.accesscontrol.authorities.dao.AuthorityDao;
import com.edupack.usermanager.role.Models.Role;
import com.edupack.usermanager.role.Repositories.RoleRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@Slf4j
public class RoleDatabaseInitializer implements ApplicationListener<ApplicationReadyEvent> {

    private final RoleRepository roleRepository;
    private final AuthorityDao authorityDao;

    public RoleDatabaseInitializer(RoleRepository roleRepository, AuthorityDao authorityDao) {
        this.roleRepository = roleRepository;
        this.authorityDao = authorityDao;
    }

    @Override
    @Transactional
    public void onApplicationEvent(ApplicationReadyEvent event) {
        log.info("Checking and seeding default Roles...");

        createRoleIfNotFound("ROLE_ADMIN", "Administrator with full access");
        createRoleIfNotFound("ROLE_STAFF", "Standard Staff access");
        createRoleIfNotFound("ROLE_STUDENT", "Student access");
    }

    private void createRoleIfNotFound(String name, String description) {
        roleRepository.findByName(name).ifPresentOrElse(
                role -> log.debug("Role {} already exists.", name),
                () -> {
                    Role role = new Role();
                    role.setName(name);
                    role.setDescription(description);
                    if ("ROLE_ADMIN".equals(name)) {
                        List<com.edupack.usermanager.accesscontrol.authorities.model.Authority> allAuthorities = authorityDao
                                .findAll();
                        for (com.edupack.usermanager.accesscontrol.authorities.model.Authority auth : allAuthorities) {
                            role.addAuthority(auth);
                        }
                    }
                    roleRepository.save(role);
                    log.info("Created default role: {}", name);
                });
    }
}
