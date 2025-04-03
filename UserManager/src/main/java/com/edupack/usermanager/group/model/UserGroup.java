package com.edupack.usermanager.group.model;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.usermanager.group.service.CreateGroupCommand;

import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

@Entity
@Getter
@Setter
public class UserGroup extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false, unique = true)
    private String name;

    public static UserGroup fromCommand(CreateGroupCommand createGroupCommand) {
        if(createGroupCommand ==null){
            return null;
        }

        UserGroup userGroup = new UserGroup();
        userGroup.update(createGroupCommand);
        return userGroup;
    }

    public void update(CreateGroupCommand createGroupCommand) {
        this.setName(createGroupCommand.getName());
    }

}
