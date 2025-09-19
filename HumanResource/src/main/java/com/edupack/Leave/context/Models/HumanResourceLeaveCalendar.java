package com.edupack.Leave.context.Models;

import com.edupack.Leave.context.services.commands.CreateLeaveCalendar;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.Date;
import java.util.Date;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Leave.context.Models
 * @Date 15/09/2023
 */
@Entity
@Getter
@Setter
public class HumanResourceLeaveCalendar extends BaseEntity {
    @Column(nullable = false)
    // @Temporal(TemporalType.DATE)
    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    private LocalDate leaveDate;

    @ManyToOne(fetch = FetchType.LAZY) // LAZY fetch is generally better for performance
    @JoinColumn(name = "leave_type_id", nullable = false) // Explicitly name the foreign key column
    private HumanResourceLeaveType leaveType;

    public static HumanResourceLeaveCalendar fromCommand(CreateLeaveCalendar createLeaveCalendar){
        if(createLeaveCalendar == null){
            return null;
        }
        HumanResourceLeaveCalendar humanResourceLeaveCalendar =new HumanResourceLeaveCalendar();
        humanResourceLeaveCalendar.update(createLeaveCalendar);
        return humanResourceLeaveCalendar;
    }

    public void update(CreateLeaveCalendar updateLeaveCalendar){
        this.setLeaveDate(updateLeaveCalendar.getLeaveDate());
    }
}
