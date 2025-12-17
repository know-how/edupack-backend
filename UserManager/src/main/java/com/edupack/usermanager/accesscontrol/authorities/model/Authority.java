package com.edupack.usermanager.accesscontrol.authorities.model;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.usermanager.accesscontrol.accessRoutes.model.Route;
import lombok.Data;

import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;
import java.util.List;

@Entity
@EntityListeners(AuditingEntityListener.class)
@Data
@org.hibernate.annotations.Cache(usage = org.hibernate.annotations.CacheConcurrencyStrategy.READ_WRITE)
public class Authority extends BaseEntity {



    @Column(nullable = false, unique = true)
    private String name;

    @OneToMany
    private List<Route> route;

}
