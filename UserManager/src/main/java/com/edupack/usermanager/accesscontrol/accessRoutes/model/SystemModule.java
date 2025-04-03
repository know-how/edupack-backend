package com.edupack.usermanager.accesscontrol.accessRoutes.model;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.usermanager.accesscontrol.accessRoutes.service.command.CreateModule;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.usermanager.accesscontrol.accessRoutes.model
 * @DATE : 12/28/2024
 */

@Entity
@Setter
@Getter
public class SystemModule extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    public static SystemModule fromCommand(CreateModule createModule){
        if (createModule == null) return null;
        SystemModule systemModule = new SystemModule();
        systemModule.setName(createModule.getName());
        return systemModule;
    }
}
