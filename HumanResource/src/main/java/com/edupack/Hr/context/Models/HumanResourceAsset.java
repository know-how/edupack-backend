package com.edupack.Hr.context.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Company asset issued to an employee (laptop, phone, vehicle, tools, etc.).
 */
@Getter
@Setter
@Entity
@Table(name = "human_resource_asset")
public class HumanResourceAsset extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(name = "serial_number")
    private String serialNumber;

    private String category;

    @Column(nullable = false)
    private String status = "IN_USE";

    @Column(name = "assigned_date")
    private LocalDate assignedDate;

    @Column(length = 1000)
    private String notes;

    @ManyToOne
    private HumanResourceEmployee employee;
}
