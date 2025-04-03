package com.edupack.Leave.context.Models;

import com.edupack.commons.enums.ApprovalStatus;
import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Leave.context.Models
 * @DATE : 01/24/2025
 */
@Entity
@Getter
@Setter
public class HumanResourceLeaveApprovalStageHistory extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    HumanResourceLeaveApplication leaveApplication;

    @OneToOne
    HumanResourceLeaveApprovalStage leaveApprovalStage;

    @Enumerated(EnumType.STRING)
    private ApprovalStatus outcomeStatus;

}
