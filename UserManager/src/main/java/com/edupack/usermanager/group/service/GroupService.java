package com.edupack.usermanager.group.service;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.usermanager.group.Repositories.GroupRepository;
import com.edupack.usermanager.group.Models.UserGroup;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@Slf4j
public class GroupService extends DomainServiceImpl<UserGroup, CreateGroupCommand, UpdateGroupCommand> {

    private final GroupRepository groupRepository;

    public GroupService(GroupRepository groupRepository) {
        super(groupRepository);
        this.groupRepository = groupRepository;
    }

    @Override
//    @PreAuthorize("hasAuthority('CREATE_GROUP')")
    public UserGroup create(CreateGroupCommand createDto) {

//        validate(createDto);

        if (groupRepository.existsByName(createDto.getName())) {
            throw new InvalidRequestException("Group with same already exist");
        }

        val group =  UserGroup.fromCommand(createDto);

        System.out.println(group);
        return groupRepository.save(group);

    }

    @Override
//    @PreAuthorize("hasAuthority('UPDATE_GROUP')")
    public UserGroup update(UpdateGroupCommand updateDto) {

//        validate(updateDto);

        groupRepository.findByName(updateDto.getName())
                .filter(group -> group.getId() != updateDto.getId())
                .ifPresent(group -> {
                    throw new InvalidRequestException("Group with same name already exist");
                });

        val group = findById(updateDto.getId());

        group.setName(updateDto.getName());

        return groupRepository.save(group);
    }

    @Override
//    @PreAuthorize("hasAuthority('DELETE_GROUP')")
    public void delete(long id) {
        super.delete(id);
    }

    @Override
    protected Class<UserGroup> getEntityClass() {
        return UserGroup.class;
    }
}
