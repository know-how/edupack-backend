package com.edupack.Payroll.context.Models;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Payroll.context.services.commands.CreateTimeOff;
import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.Date;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Payroll.context.Models
 * @DATE : 01/22/2025
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
public class HumanResourcePayrollTimeOff extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "employee_id")
    private HumanResourceEmployee employee;

    @ManyToOne
    @JoinColumn(name = "time_off_type_id")
    private HumanResourcePayrollTimeOffType timeOffType;

    private LocalDate startDate;

    private LocalDate endDate;

    private Double duration;
    private String status;

    public static HumanResourcePayrollTimeOff fromCommand(CreateTimeOff createTimeOff){
        if (createTimeOff == null){
            return null;
        }
        HumanResourcePayrollTimeOff timeOff = new HumanResourcePayrollTimeOff();
        timeOff.update(createTimeOff);
        return timeOff;
    }

    public void update(CreateTimeOff createTimeOff){
        this.setStartDate(createTimeOff.getStartDate());
        this.setEndDate(createTimeOff.getEndDate());
        this.setDuration(createTimeOff.getDuration());
        this.setStatus(createTimeOff.getStatus());

    }
}
