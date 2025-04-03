package com.edupack.commons.jpa.Models;

import com.edupack.commons.enums.ApprovalStatus;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.MappedSuperclass;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.commons.jpa.Models
 * @DATE : 02/11/2025
 */
@EqualsAndHashCode(callSuper = true)
@Data
@MappedSuperclass
public class ApprovalStageHistory extends BaseEntity {

    @Enumerated(EnumType.STRING)
    private ApprovalStatus outcome;

    private String comment;
}
