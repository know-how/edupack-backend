package com.edupack.usermanager.accesscontrol.groupauthorities.service;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.usermanager.accesscontrol.authorities.dao.AuthorityDao;
import com.edupack.usermanager.accesscontrol.groupauthorities.dao.GroupAuthorityDao;
import com.edupack.usermanager.accesscontrol.groupauthorities.model.GroupAuthority;
import com.edupack.usermanager.group.Repositories.GroupRepository;
import lombok.val;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.HashSet;

import static com.edupack.commons.validations.Validations.validate;

@Service
@Transactional
public class GroupAuthorityService extends DomainServiceImpl<GroupAuthority, CreateGroupAuthorityCommand,
        GroupAuthority> {

    private final AuthorityDao authorityDao;

    private final GroupRepository groupRepository;

    private final GroupAuthorityDao groupAuthorityDao;

    public GroupAuthorityService(GroupAuthorityDao groupAuthorityDao, AuthorityDao authorityDao, GroupRepository groupRepository) {
        super(groupAuthorityDao);
        this.authorityDao = authorityDao;
        this.groupRepository = groupRepository;
        this.groupAuthorityDao = groupAuthorityDao;
    }

    @Override
    @PreAuthorize("hasAuthority('CREATE_GROUP_AUTHORITY') or hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    public GroupAuthority create(CreateGroupAuthorityCommand createGroupAuthorityCommand) {

        validate(createGroupAuthorityCommand);

        val group = groupRepository.findById(createGroupAuthorityCommand.getGroupId())
                .orElseThrow(() -> new RecordNotFoundException("Group record was not found"));

        val authority = authorityDao.findById(createGroupAuthorityCommand.getAuthorityId())
                .orElseThrow(() -> new RecordNotFoundException("Authority record was not found"));

        if (groupAuthorityDao.existsByAuthorityAndUserGroup(authority, group)) {
            throw new InvalidRequestException("Authority already assigned to the group");
        }

        val groupAuthority = new GroupAuthority();

        groupAuthority.setAuthority(authority);

        groupAuthority.setUserGroup(group);

        return groupAuthorityDao.save(groupAuthority);
    }

    @Override
    @PreAuthorize("hasAuthority('DELETE_GROUP_AUTHORITY') or hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    public void delete(long id) {
        super.delete(id);
    }

    @Override
    public GroupAuthority update(GroupAuthority updateDto) {
        throw new UnsupportedOperationException("Operation not supported");
    }

    public Collection<GroupAuthority> findByGroup(long groupId) {
        return groupAuthorityDao.findByUserGroup_Id(groupId);
    }

    @Override
    protected Class<GroupAuthority> getEntityClass() {
        return GroupAuthority.class;
    }

    public Page<GroupAuthority> findByGroup(long groupId, Pageable pageable) {
        return groupAuthorityDao.findByUserGroup_Id(groupId, pageable);
    }

    public Collection<GroupAuthority> createAuthorities(CreateGroupAuthorityCommand createGroupAuthorityCommand) {

        validate(createGroupAuthorityCommand);

        val group = groupRepository.findById(createGroupAuthorityCommand.getGroupId())
                .orElseThrow(() -> new RecordNotFoundException("Group record was not found"));

        val groupAuthorities = new HashSet<GroupAuthority>();

        createGroupAuthorityCommand.getAuthorityIds().forEach(id -> {

            val authority = authorityDao.findById(id)
                    .orElseThrow(() -> new RecordNotFoundException("Authority record was not found for id " + id));

            if (groupAuthorityDao.existsByAuthorityAndUserGroup(authority, group)) {
                return;
            }

            val groupAuthority = new GroupAuthority();

            groupAuthority.setAuthority(authority);

            groupAuthority.setUserGroup(group);

            val persistedGroupAuthority = groupAuthorityDao.save(groupAuthority);

            groupAuthorities.add(persistedGroupAuthority);

        });

        return groupAuthorities;

    }

    public void delete(Collection<Long> groupAuthorityIds) {
        val authoritiesToBeDeleted = groupAuthorityDao.findAllById(groupAuthorityIds);
        groupAuthorityDao.deleteAll(authoritiesToBeDeleted);
    }
}
