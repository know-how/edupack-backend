package com.edupack.usermanager.accesscontrol.groupuser;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.usermanager.group.dao.GroupDao;
import com.edupack.usermanager.user.repository.UserRepository;
import com.edupack.usermanager.user.model.User;
import lombok.val;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UserGroupService {

    private final UserRepository userRepository;

    private final GroupDao groupDao;


    public UserGroupService(UserRepository userRepository, GroupDao groupDao) {
        this.userRepository = userRepository;
        this.groupDao = groupDao;
    }

    @PreAuthorize("hasAuthority('CREATE_GROUP_USER') or hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    public User changeUserGroup(UserGroupCommand userGroupCommand) {

        val user = userRepository.findById(userGroupCommand.getUserId())
                .orElseThrow(() -> new RecordNotFoundException("User record was not found"));

        val group = groupDao.findById(userGroupCommand.getGroupId())
                .orElseThrow(() -> new RecordNotFoundException("Group record was not found"));

        if (user.getUserGroup().equals(group)) {
            throw new InvalidRequestException("User already assigned to group");
        }

        user.setUserGroup(group);

        return userRepository.save(user);

    }

}
