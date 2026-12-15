package com.edupack.fleetmanagement.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Fleet driver master data. Maps the {@code vehicle_driver} table.
 */
@Entity
@Table(name = "vehicle_driver")
@Data
@EqualsAndHashCode(callSuper = true)
public class VehicleDriver extends BaseEntity {

    @Column(name = "name", nullable = false, length = 120)
    private String name;

    @Column(name = "license_class", length = 50)
    private String licenseClass;

    @Column(name = "license_number", length = 60)
    private String licenseNumber;

    @Column(name = "license_copy_url", length = 1000)
    private String licenseCopyUrl;
}
