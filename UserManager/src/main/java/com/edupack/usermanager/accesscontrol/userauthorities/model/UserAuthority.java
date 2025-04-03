package com.edupack.usermanager.accesscontrol.userauthorities.model;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.usermanager.accesscontrol.authorities.model.Authority;
import com.edupack.usermanager.user.model.User;
import lombok.Data;

import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Data

@EntityListeners(AuditingEntityListener.class)
public class UserAuthority extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @ManyToOne(optional = false)
    private User user;

    @ManyToOne(optional = false)
    private Authority authority;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UserAuthority)) return false;
        if (!super.equals(o)) return false;
        UserAuthority that = (UserAuthority) o;
        return getId() == that.getId() &&
                getUser().equals(that.getUser()) &&
                getAuthority().equals(that.getAuthority());
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), getId(), getUser(), getAuthority());
    }
}
