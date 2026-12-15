package com.edupack.workspace.models;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "project_risk")
public class ProjectRisk extends BaseEntity {

    @Column(name = "project_id", nullable = false)
    private Long projectId;

    @Column(nullable = false)
    private String title;

    private String category;

    private String likelihood;

    private String impact;

    @Column(name = "risk_score")
    private Integer riskScore;

    private String status = "OPEN";

    @Column(name = "owner_employee_id")
    private Long ownerEmployeeId;

    @Column(name = "mitigation_plan", length = 3000)
    private String mitigationPlan;
}
