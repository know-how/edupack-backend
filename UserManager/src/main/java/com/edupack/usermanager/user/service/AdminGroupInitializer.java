package com.edupack.usermanager.user.service;

import com.edupack.usermanager.group.Models.UserGroup;
import com.edupack.usermanager.group.Repositories.GroupRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.Transactional;

/**
 * Ensures the ADMIN group always exists. Membership of this group is the
 * single admin bypass in {@code ModulePermissionSyncService.isAdmin}.
 */
@Configuration
@Slf4j
public class AdminGroupInitializer implements InitializingBean {

    private final GroupRepository groupRepository;

    public AdminGroupInitializer(GroupRepository groupRepository) {
        this.groupRepository = groupRepository;
    }

    @Transactional
    @Override
    public void afterPropertiesSet() {
        if (groupRepository.findByName("ADMIN").isEmpty()) {
            UserGroup group = new UserGroup();
            group.setName("ADMIN");
            groupRepository.save(group);
            log.info("Created ADMIN group");
        }
    }
}
