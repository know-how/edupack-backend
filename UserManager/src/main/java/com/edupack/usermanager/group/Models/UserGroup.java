package com.edupack.usermanager.group.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.usermanager.accesscontrol.accessRoutes.model.Route;
import com.edupack.usermanager.group.service.CreateGroupCommand;
import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@org.hibernate.annotations.Cache(usage = org.hibernate.annotations.CacheConcurrencyStrategy.READ_WRITE)
public class UserGroup extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String name;

    @OneToMany
    @JoinTable(name = "user_group_route",
            joinColumns = @JoinColumn(name = "user_group_id"),
            inverseJoinColumns = @JoinColumn(name = "route_id"))
    @JsonIgnore
    private List<Route> route = new ArrayList<>();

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
