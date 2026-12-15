package com.edupack.systemmodules.model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(
        name = "system_module_registry",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_system_module_registry_route",
                columnNames = "route"
        )
)
public class SystemModuleRegistry extends BaseEntity {

    @Column(nullable = false, length = 255)
    private String route;

    @Column(name = "display_name", length = 255)
    private String displayName;

    @Column(length = 120)
    private String category;

    @Column(nullable = false, length = 20)
    private String status = "ACTIVE";

    @Column(nullable = false)
    private boolean visible = true;
}
