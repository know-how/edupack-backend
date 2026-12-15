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
@Table(name = "lecturer_profile")
public class LecturerProfile extends BaseEntity {

    @Column(name = "employee_id", nullable = false, unique = true)
    private Long employeeId;

    @Column(name = "staff_number", length = 64)
    private String staffNumber;

    private String qualification;

    private String specialization;

    private String office;

    private String phone;

    @Column(name = "max_weekly_hours")
    private Integer maxWeeklyHours = 20;

    private String status = "ACTIVE";
}
