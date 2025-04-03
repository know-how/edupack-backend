package com.edupack.usermanager.accesscontrol.accessRoutes.model;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.usermanager.accesscontrol.accessRoutes.service.command.CreateRoute;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.usermanager.accesscontrol.authorities.model
 * @Date 01/12/2023
 */
@Entity
@Getter
@Setter
public class Route extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false , unique = true)
    private String name;

    @Column(nullable = false, unique = true)
    private String path;

    @ManyToOne(fetch = FetchType.LAZY)
    private SystemModule systemModule;

    public static Route fromCommand(CreateRoute createRoute){
        if(createRoute == null){
            return null;
        }
        return new Route();
    }
}
