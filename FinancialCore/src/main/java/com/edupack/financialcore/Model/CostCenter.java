package com.edupack.financialcore.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Maps the V2 {@code cost_center} table extended by V57 with department /
 * sub-department ownership and the ERP module route that posts to it.
 */
@Entity
@Table(name = "cost_center", uniqueConstraints = @UniqueConstraint(name = "uk_cost_center_code", columnNames = "code"))
@Data
@EqualsAndHashCode(callSuper = true)
public class CostCenter extends BaseEntity {

    @Column(nullable = false, length = 50)
    private String code;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(name = "department_id")
    private Long departmentId;

    @Column(name = "sub_department_id")
    private Long subDepartmentId;

    @Column(name = "module_route", length = 255)
    private String moduleRoute;
}
