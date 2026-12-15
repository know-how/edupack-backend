package com.edupack.usermanager.accesscontrol.accessRoutes.model;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.usermanager.accesscontrol.accessRoutes.model
 * @Date 01/12/2023
 */
@Entity
@Table(uniqueConstraints = @UniqueConstraint(
        name = "uk_route_method_path", columnNames = {"method", "path"}))
@Getter
@Setter
public class Route extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String name;

    @Column(nullable = false)
    private String method;

    @Column(nullable = false)
    private String path;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnore
    private SystemModule systemModule;

    @Column(nullable = false, length = 20)
    private String status = "ACTIVE";

    @Column(nullable = false)
    private boolean enabled = true;
}
