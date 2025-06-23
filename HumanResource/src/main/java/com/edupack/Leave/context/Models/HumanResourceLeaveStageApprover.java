package com.edupack.Leave.context.Models;

import com.edupack.commons.Entity.Approver;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Leave.context.Models
 * @Date 15/09/2023
 */
@Entity
@Getter
@Setter
public class HumanResourceLeaveStageApprover extends Approver {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JsonIgnore
    private HumanResourceLeaveApprovalStage stage;
}
