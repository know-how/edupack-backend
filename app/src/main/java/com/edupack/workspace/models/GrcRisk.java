package com.edupack.workspace.models;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "grc_risk_register")
public class GrcRisk extends BaseEntity {

    @Column(name = "risk_code", nullable = false, unique = true, length = 64)
    private String riskCode;

    @Column(nullable = false)
    private String title;

    @Column(length = 2000)
    private String description;

    private String category;

    private String likelihood;

    private String impact;

    @Column(name = "risk_score")
    private Integer riskScore;

    private String status = "OPEN";

    @Column(name = "owner_employee_id")
    private Long ownerEmployeeId;

    @Column(name = "department_id")
    private Long departmentId;

    @Column(name = "mitigation_plan", length = 3000)
    private String mitigationPlan;

    @Column(name = "due_date")
    private LocalDate dueDate;
}
