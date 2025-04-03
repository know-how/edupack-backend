package com.edupack.TimeAttendance.context.services.comands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDate;
import java.util.Date;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.TimeAttendance.context.services.comands
 * @DATE : 01/25/2025
 */
@Data
public class CreateAttendanceTimeCheck {

    @JsonIgnore
    private Long id;

    private LocalDate attendanceTime;

    private LocalDate departTime;

    private String deviceUsed;
}
