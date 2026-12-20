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
@Table(name = "hr_onboarding_case")
public class HrOnboardingCase extends BaseEntity {

    @Column(name = "employee_id", nullable = false)
    private Long employeeId;
    @Column(name = "employee_name")
    private String employeeName;
    @Column(name = "employee_number")
    private String employeeNumber;
    private String email;
    @Column(name = "position_title")
    private String positionTitle;
    @Column(name = "department_name")
    private String departmentName;
    @Column(name = "vacancy_id")
    private Long vacancyId;
    @Column(name = "vacancy_title")
    private String vacancyTitle;
    @Column(name = "vacancy_source")
    private String vacancySource;
    @Column(name = "joining_date")
    private LocalDate joiningDate;
    @Column(name = "start_date")
    private LocalDate startDate;
    @Column(name = "completed_date")
    private LocalDate completedDate;
    private String status = "IN_PROGRESS";
    private Integer progress = 0;
    private String notes;
}
