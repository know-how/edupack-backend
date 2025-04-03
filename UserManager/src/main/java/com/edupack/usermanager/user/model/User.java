package com.edupack.usermanager.user.model;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.usermanager.group.model.UserGroup;
import com.edupack.usermanager.user.service.create.CreateUserCommand;
import lombok.Data;

import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import jakarta.persistence.*;
import java.util.*;

@Data
@Entity
@EntityListeners(AuditingEntityListener.class)

public class User extends BaseEntity implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    @JsonIgnore
    private String password;

    private boolean enabled;

    @ManyToOne(optional = false)
    private UserGroup userGroup;

    @OneToOne(optional = false)
    private HumanResourceEmployee employee;

    @Column(nullable = false, unique = true)
    private String email;

//    @ManyToMany(fetch = FetchType.EAGER)
//    private List<>

    @Transient
    private Set<GrantedAuthority> authorities;

    public static User fromCommand(CreateUserCommand userCommand) {

        if (userCommand == null) {
            return null;
        }
        User user = new User();
        user.setUsername(userCommand.getUsername());
        user.setEmail(userCommand.getEmail());
        user.setEnabled(true);

        return user;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User)) return false;
        if (!super.equals(o)) return false;
        User user = (User) o;
        return getId() == user.getId() &&
                getUsername().equals(user.getUsername());
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), getId(), getUsername());
    }

    public void addAuthority(SimpleGrantedAuthority authority) {
        if (authorities == null) {
            authorities = new HashSet<>();
        }
        authorities.add(authority);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public boolean isAccountNonExpired() {
        return enabled;
    }

    @Override
    public boolean isAccountNonLocked() {
        return enabled;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return enabled;
    }
}
