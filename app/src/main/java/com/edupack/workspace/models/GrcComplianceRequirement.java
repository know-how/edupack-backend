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
@Table(name = "grc_compliance_register")
public class GrcComplianceRequirement extends BaseEntity {

    @Column(name = "requirement_code", nullable = false, unique = true, length = 64)
    private String requirementCode;

    @Column(nullable = false)
    private String title;

    private String regulation;

    @Column(name = "requirement_text", length = 3000)
    private String requirementText;

    @Column(name = "owner_employee_id")
    private Long ownerEmployeeId;

    @Column(name = "department_id")
    private Long departmentId;

    @Column(name = "due_date")
    private LocalDate dueDate;

    private String status = "PENDING";

    @Column(length = 2000)
    private String evidence;

    @Column(name = "last_reviewed_date")
    private LocalDate lastReviewedDate;
}
