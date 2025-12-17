package com.edupack.usermanager.role.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.usermanager.accesscontrol.authorities.model.Authority;
import com.edupack.usermanager.role.services.commands.CreateRoleCommand;
import lombok.Getter;
import lombok.Setter;
import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
public class Role extends BaseEntity {

    private String name;
    private String description;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "role_authorities", joinColumns = @JoinColumn(name = "role_id"), inverseJoinColumns = @JoinColumn(name = "authority_id"))
    private Set<Authority> authorities = new HashSet<>();

    public void addAuthority(Authority authority) {
        this.authorities.add(authority);
    }

    public static Role fromCommand(CreateRoleCommand command) {
        Role role = new Role();
        role.setName(command.getName());
        role.setDescription(command.getDescription());
        return role;
    }
}
