package com.edupack.workspace.models;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "project_workspace")
public class ProjectWorkspace extends BaseEntity {

    @Column(name = "project_code", nullable = false, unique = true, length = 64)
    private String projectCode;

    @Column(nullable = false)
    private String name;

    @Column(length = 3000)
    private String description;

    private String status = "PLANNING";

    private String priority = "MEDIUM";

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "manager_employee_id")
    private Long managerEmployeeId;

    @Column(name = "department_id")
    private Long departmentId;

    @Column(name = "budget_amount")
    private BigDecimal budgetAmount = BigDecimal.ZERO;

    @Column(name = "spent_amount")
    private BigDecimal spentAmount = BigDecimal.ZERO;

    private Integer progress = 0;

    private String health = "ON_TRACK";
}
