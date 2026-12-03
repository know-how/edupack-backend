package com.edupack.usermanager.accesscontrol.groupuser;

import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.usermanager.group.Models.UserGroup;
import com.edupack.usermanager.group.Repositories.GroupRepository;
import com.edupack.usermanager.user.repository.UserRepository;
import com.edupack.usermanager.user.model.User;
import lombok.val;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.HashSet;

@Service
@Transactional
public class UserGroupService {

    private final UserRepository userRepository;
    private final GroupRepository groupRepository;

    public UserGroupService(UserRepository userRepository, GroupRepository groupRepository) {
        this.userRepository = userRepository;
        this.groupRepository = groupRepository;
    }

    @PreAuthorize("hasAuthority('USERMANAGER:PATCH:/v1/access-control/assign-user-groups') or hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    public User assignGroups(UserGroupCommand userGroupCommand) {
        val user = userRepository.findById(userGroupCommand.getUserId())
                .orElseThrow(() -> new RecordNotFoundException("User record was not found"));

        val groupIds = userGroupCommand.getGroupIds() == null
                ? new HashSet<Long>()
                : new HashSet<>(userGroupCommand.getGroupIds());
        val groups = groupRepository.findAllById(groupIds);
        if (groups.size() != groupIds.size()) {
            throw new RecordNotFoundException("One or more groups were not found");
        }

        user.setUserGroups(new HashSet<>(groups));

        return userRepository.save(user);
    }

    public Collection<UserGroup> findGroups(long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RecordNotFoundException("User record was not found"))
                .getUserGroups();
    }
}
