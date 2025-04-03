package com.edupack.TimeAttendance.context.models;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.TimeAttendance.context.services.comands.CreateAttendanceTimeCheck;
import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.TimeAttendance.context.models
 * @DATE : 01/25/2025
 */
@Entity
@Setter
@Getter
public class HumanResourceTimeTracking extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private HumanResourceEmployee employee;

    private Double hoursWorked;

    public static HumanResourceTimeTracking create(HumanResourceEmployee employee, Double hoursWorked) {
        HumanResourceTimeTracking humanResourceTimeTracking = new HumanResourceTimeTracking();
        humanResourceTimeTracking.setHoursWorked(hoursWorked);
        return humanResourceTimeTracking;
    }
}
