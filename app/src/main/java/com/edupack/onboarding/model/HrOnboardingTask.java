package com.edupack.onboarding.model;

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
@Table(name = "hr_onboarding_task")
public class HrOnboardingTask extends BaseEntity {

    @Column(name = "case_id", nullable = false)
    private Long caseId;
    private String title;
    private String category;
    private String description;
    @Column(name = "due_date")
    private LocalDate dueDate;
    private String status = "PENDING";
    @Column(name = "assigned_to")
    private String assignedTo;
    @Column(name = "completed_date")
    private LocalDate completedDate;
    @Column(name = "sort_order")
    private Integer sortOrder = 0;
}
