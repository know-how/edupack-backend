package com.edupack.usermanager.user.model;

import com.edupack.usermanager.user.model.enums.UserSourceType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.usermanager.group.Models.UserGroup;
import com.edupack.usermanager.user.service.commands.CreateUserCommand;
import lombok.Data;
import com.edupack.parameters.campus.Models.Campus;

//import org.hibernate.annotations.AnyMetaDef;
//import org.hibernate.annotations.MetaValue;
//import org.hibernate.annotations.Any;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import jakarta.persistence.*;
import java.util.*;

@Data
@Entity
@Table(name = "users")
@EntityListeners(AuditingEntityListener.class)
@org.hibernate.annotations.Cache(usage = org.hibernate.annotations.CacheConcurrencyStrategy.READ_WRITE)
public class User extends BaseEntity implements UserDetails {

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    @JsonIgnore
    private String password;

    private boolean enabled;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "user_groups",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "user_group_id"))
    private Set<UserGroup> userGroups = new HashSet<>();

    // @OneToOne(optional = false)
    // private HumanResourceEmployee employee;

    // --- REFACTORED POLYMORPHIC ASSOCIATION FOR HIBERNATE 6 ---
    // The @Any and @AnyMetaDef annotations have been removed in Hibernate 6.x.
    // To achieve a similar polymorphic association where a User can be linked
    // to different entity types (Employee, Student, Supplier) via a type identifier
    // and an ID, you now typically manage these two pieces of information directly
    // in the User entity.

    // This field will store the ID of the related entity (Employee, Student, or
    // Supplier).
    // It should be nullable as a User might not always be linked to a specific
    // source yet.
    @Column(name = "source_id")
    private Long sourceId;

    // This field will store the type identifier (e.g., "EMPLOYEE", "STUDENT",
    // "SUPPLIER").
    // You could also use an Enum for better type safety (e.g., private
    // UserSourceType sourceType;).
    @Column(name = "source_type")
    @Enumerated(EnumType.STRING)
    private UserSourceType sourceType;

    // Note: The 'UserSource' interface or class you might have had for the
    // 'userSource'
    // field is no longer directly used as the type for an ORM-managed polymorphic
    // field.
    // You will need to implement logic in your service layer to retrieve the
    // specific
    // HumanResourceEmployee, AdmissionStudent, or Supplier object based on these
    // 'sourceId' and 'sourceType' fields.

    // Example of how you might retrieve the associated entity in a service method:
    /*
     * // Assuming you have repositories injected into your service
     * 
     * @Autowired private HumanResourceEmployeeRepository employeeRepository;
     * 
     * @Autowired private AdmissionStudentRepository studentRepository;
     * 
     * @Autowired private SupplierRepository supplierRepository;
     * 
     * public Object getAssociatedUserSource(User user) {
     * if (user.getSourceType() == null || user.getSourceId() == null) {
     * return null;
     * }
     * return switch (user.getSourceType()) {
     * case "EMPLOYEE" ->
     * employeeRepository.findById(user.getSourceId()).orElse(null);
     * case "STUDENT" ->
     * studentRepository.findById(user.getSourceId()).orElse(null);
     * case "SUPPLIER" ->
     * supplierRepository.findById(user.getSourceId()).orElse(null);
     * default -> null;
     * };
     * }
     */

    @Column(nullable = false, unique = true)
    private String email;

    // @ManyToMany(fetch = FetchType.EAGER)
    // private List<>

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
        user.setSourceId(userCommand.getSourceId());
        if (userCommand.getSourceType() != null) {
            user.setSourceType(UserSourceType.valueOf(userCommand.getSourceType().toUpperCase(Locale.ROOT)));
        }
        return user;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof User))
            return false;
        if (!super.equals(o))
            return false; // Assuming BaseEntity has its own equals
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

    public void addGroup(UserGroup group) {
        userGroups.add(group);
    }

    @ManyToOne
    private Campus campus; // Added Campus field

    /**
     * Permissions come only from the user's group and direct user authority
     * links, populated by {@code JwtUserDetailsService}.
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities == null ? Set.of() : authorities;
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