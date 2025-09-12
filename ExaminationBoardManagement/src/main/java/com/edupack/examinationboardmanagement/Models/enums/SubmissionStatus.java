package com.edupack.examinationboardmanagement.Models.enums;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.examinationboardmanagement.Models.enums
 * @DATE : 06/22/2025
 */
public enum SubmissionStatus {
    PENDING_MODERATION,
    MODERATED,
    AWAITING_BOARD_APPROVAL,
    APPROVED_BY_BOARD,
    REJECTED_BY_BOARD // If board requests review
}

