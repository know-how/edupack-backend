package com.edupack.usermanager.group.service;

import com.edupack.usermanager.group.Repositories.GroupRepository;
import com.edupack.usermanager.group.Models.UserGroup;
import lombok.extern.slf4j.Slf4j;
import lombok.val;

import java.util.Collection;

@Slf4j
public abstract class GroupsInitializationStrategy {

    protected final GroupRepository groupRepository;

    protected GroupsInitializationStrategy(GroupRepository groupRepository) {
        this.groupRepository = groupRepository;
    }

    protected void persistAuthorities(Collection<String> groups) {
        groups.forEach(groupName -> {
            val exists = groupRepository.existsByName(groupName);
            if (exists) {
                return;
            }
            val authority = new UserGroup();
            authority.setName(groupName);
            groupRepository.save(authority);
            log.debug("### Group created : {}", groupName);
        });
    }

}
