package com.edupack.fleetmanagement.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Fleet manager contact details. Maps the {@code vehicle_manager_detail} table.
 */
@Entity
@Table(name = "vehicle_manager_detail")
@Data
@EqualsAndHashCode(callSuper = true)
public class VehicleManagerDetail extends BaseEntity {

    @Column(name = "name", nullable = false, length = 120)
    private String name;

    @Column(name = "email", length = 150)
    private String email;

    @Column(name = "phone_number", length = 30)
    private String phoneNumber;
}
