package com.edupack.usermanager.accesscontrol.accessRoutes.model;

import com.edupack.commons.jpa.Models.BaseEntity;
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


    @Column(nullable = false)
    private String name;
}
