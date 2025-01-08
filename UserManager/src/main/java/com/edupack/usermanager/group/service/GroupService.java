package com.edupack.usermanager.group.service;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.usermanager.group.dao.GroupDao;
import com.edupack.usermanager.group.model.UserGroup;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.edupack.commons.validations.Validations.validate;

@Service
@Transactional
@Slf4j
public class GroupService extends DomainServiceImpl<UserGroup, CreateGroupCommand, UpdateGroupCommand> {

    private final GroupDao groupDao;

    public GroupService(GroupDao groupDao) {
        super(groupDao);
        this.groupDao = groupDao;
    }

    @Override
//    @PreAuthorize("hasAuthority('CREATE_GROUP')")
    public UserGroup create(CreateGroupCommand createDto) {

//        validate(createDto);

        if (groupDao.existsByName(createDto.getName())) {
            throw new InvalidRequestException("Group with same already exist");
        }

        val group =  UserGroup.fromCommand(createDto);

        System.out.println(group);
        return groupDao.save(group);

    }

    @Override
//    @PreAuthorize("hasAuthority('UPDATE_GROUP')")
    public UserGroup update(UpdateGroupCommand updateDto) {

//        validate(updateDto);

        groupDao.findByName(updateDto.getName())
                .filter(group -> group.getId() != updateDto.getId())
                .ifPresent(group -> {
                    throw new InvalidRequestException("Group with same name already exist");
                });

        val group = findById(updateDto.getId());

        group.setName(updateDto.getName());

        return groupDao.save(group);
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
