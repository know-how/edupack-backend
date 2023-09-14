package com.edupack.Leave.context.Models;

import com.edupack.Hr.context.models.HumanResourceEmployee;
import com.edupack.enums.Employee;
import com.fasterxml.jackson.annotation.JsonFormat;

import javax.persistence.*;
import java.util.Date;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.com.edupack.projects.Models
 * @Date 8/11/2022
 */
public class HumanResourceLeaveApplication {
    /* Created by knowhow on 8/11/2022 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @Temporal(TemporalType.DATE)
    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    private Date startDate;

    @Column(nullable = false)
    @Temporal(TemporalType.DATE)
    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    private Date endDate;

    @OneToOne
    private HumanResourceEmployee employee;

    @OneToOne
    private HumanResourceLeaveType leaveType;

    private String reason;

    private String status;
}
 