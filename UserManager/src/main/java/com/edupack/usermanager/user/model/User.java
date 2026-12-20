package com.edupack.usermanager.user.model;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.parameters.campus.Models.Campus;
import com.edupack.usermanager.group.Models.UserGroup;
import com.edupack.usermanager.user.model.enums.UserSourceType;
import com.edupack.usermanager.user.service.commands.CreateUserCommand;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.*;

@Getter
@Setter
@Entity
@Table(
    name = "users",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_users_username", columnNames = "username"),
        @UniqueConstraint(name = "uk_users_email",    columnNames = "email")
    }
)
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "authorities"})
public class User extends BaseEntity implements UserDetails {

    @Column(nullable = false)
    private String username;

    @Column(nullable = false)
    @JsonIgnore
    private String password;

    @Column(nullable = false)
    private boolean enabled;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "user_groups",
        joinColumns        = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "user_group_id")
    )
    private Set<UserGroup> userGroups = new HashSet<>();

    /**
     * Polymorphic link to the "source" entity (Employee / Student / Supplier).
     * Hibernate 6 removed @Any/@AnyMetaDef, so we store type + id and resolve
     * in the service layer. See UserSourceResolver.
     */
    @Column(name = "source_id")
    private Long sourceId;

    @Column(name = "source_type")
    @Enumerated(EnumType.STRING)
    private UserSourceType sourceType;

    @Column(nullable = false)
    private String email;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campus_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Campus campus;

    /**
     * Authorities are NOT persisted — they are populated at login time by
     * JwtUserDetailsService from groups + direct grants.
     */
    @Transient
    private Set<GrantedAuthority> authorities;

    // ---------------------------------------------------------------
    // Factory
    // ---------------------------------------------------------------

    public static User fromCommand(CreateUserCommand command) {
        if (command == null) {
            return null;
        }
        User user = new User();
        user.setUsername(command.getUsername());
        user.setEmail(command.getEmail());
        user.setEnabled(true);
        user.setSourceId(command.getSourceId());
        if (command.getSourceType() != null) {
            user.setSourceType(parseSourceType(command.getSourceType()));
        }
        return user;
    }

    private static UserSourceType parseSourceType(String raw) {
        try {
            return UserSourceType.valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Unknown user source type: " + raw, ex);
        }
    }

    // ---------------------------------------------------------------
    // Domain helpers
    // ---------------------------------------------------------------

    public void addAuthority(SimpleGrantedAuthority authority) {
        if (authorities == null) {
            authorities = new HashSet<>();
        }
        authorities.add(authority);
    }

    public void addGroup(UserGroup group) {
        if (group != null) {
            userGroups.add(group);
        }
    }

    // ---------------------------------------------------------------
    // UserDetails
    // ---------------------------------------------------------------

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities == null ? Set.of() : Collections.unmodifiableSet(authorities);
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

    // ---------------------------------------------------------------
    // equals / hashCode — identity-based, null-safe, proxy-safe
    // ---------------------------------------------------------------

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User other)) return false;
        // Unsaved entities are only equal to themselves (handled above).
        return getId() != null && Objects.equals(getId(), other.getId());
    }

    @Override
    public int hashCode() {
        // Constant per class is the JPA-safe choice: stable across
        // managed/detached states and never changes after insert.
        return User.class.hashCode();
    }

    @Override
    public String toString() {
        // Never log password or lazy collections.
        return "User{id=" + getId() + ", username='" + username + "'}";
    }
}
