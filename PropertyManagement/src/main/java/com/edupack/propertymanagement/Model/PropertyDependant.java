package com.edupack.propertymanagement.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "property_dependant")
@Getter
@Setter
public class PropertyDependant extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "property_id", nullable = false)
    private PropertyDetail property;

    @Column(name = "full_name", length = 255)
    private String fullName;

    @Column(name = "gender", length = 32)
    private String gender;

    @Column(name = "national_id", length = 64)
    private String nationalId;

    @Column(name = "relationship", length = 64)
    private String relationship;
}
