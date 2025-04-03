package com.edupack.Leave.context.Models;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Leave.context.services.commands.CreateLeaveApplication;
import com.edupack.Recruitment.context.Models.RecruitmentApplicantApprovalStage;
import com.edupack.enums.LeaveStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.Date;
import java.util.Date;
import java.util.List;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.com.edupack.projects.Models
 * @Date 8/11/2022
 */
@Entity
@Getter
@Setter
public class HumanResourceLeaveApplication {
    /* Created by knowhow on 8/11/2022 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @Temporal(TemporalType.DATE)
    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    private LocalDate startDate;

    @Column(nullable = false)
    @Temporal(TemporalType.DATE)
    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    private LocalDate endDate;

    @OneToOne
    private HumanResourceEmployee employee;

    @OneToOne
    private HumanResourceLeaveType leaveType;

    private String reason;

    @Enumerated(EnumType.STRING)
    private LeaveStatus status;

    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JsonIgnoreProperties(value = {"applications", "hibernateLazyInitializer"})
    private HumanResourceLeaveApprovalStage stage;

    @OneToMany
    private List<HumanResourceLeaveApprovalStageHistory> approvalStageHistories;

    public static HumanResourceLeaveApplication fromCommand(CreateLeaveApplication createLeaveApplication){
        if(createLeaveApplication == null){
            return null;
        }

        HumanResourceLeaveApplication humanResourceLeaveApplication = new HumanResourceLeaveApplication();
        humanResourceLeaveApplication.update(createLeaveApplication);
        return humanResourceLeaveApplication;
    }

    public void update(CreateLeaveApplication updateLeaveApplication){
        this.setStartDate(updateLeaveApplication.getStartDate());
        this.setEndDate(updateLeaveApplication.getEndDate());
        this.setReason(updateLeaveApplication.getReason());
        this.setStatus(updateLeaveApplication.getStatus());
    }
}
 