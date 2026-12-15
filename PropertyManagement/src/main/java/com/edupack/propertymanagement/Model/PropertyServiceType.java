package com.edupack.propertymanagement.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "property_service_type")
@Getter
@Setter
public class PropertyServiceType extends BaseEntity {

    @Column(name = "name", nullable = false, length = 255)
    private String name;
}
