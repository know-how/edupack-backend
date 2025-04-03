package com.edupack.usermanager.accesscontrol.groupauthorities.model;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.usermanager.accesscontrol.authorities.model.Authority;
import com.edupack.usermanager.group.model.UserGroup;
import lombok.Data;

import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Data

@EntityListeners(AuditingEntityListener.class)
public class GroupAuthority extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @ManyToOne(optional = false)
    private UserGroup userGroup;

    @ManyToOne(optional = false)
    private Authority authority;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof GroupAuthority)) return false;
        if (!super.equals(o)) return false;
        GroupAuthority that = (GroupAuthority) o;
        return getId() == that.getId() &&
                getUserGroup().equals(that.getUserGroup()) &&
                getAuthority().equals(that.getAuthority());
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), getId(), getUserGroup(), getAuthority());
    }
}
