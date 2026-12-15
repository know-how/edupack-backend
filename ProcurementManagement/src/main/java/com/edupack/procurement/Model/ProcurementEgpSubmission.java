package com.edupack.procurement.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "procurement_egp_submission")
@Getter
@Setter
public class ProcurementEgpSubmission extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "rfq_id", nullable = false)
    private ProcurementRfqHeader rfq;

    @Column(nullable = false, length = 32)
    private String status;

    @Column(length = 120)
    private String reference;

    @Column(name = "request_payload", columnDefinition = "text")
    private String requestPayload;

    @Column(name = "response_body", columnDefinition = "text")
    private String responseBody;

    @Column(name = "error_message", length = 1000)
    private String errorMessage;

    @Column(name = "http_status")
    private Integer httpStatus;

    @Column(name = "attempted_by", length = 120)
    private String attemptedBy;

    @Column(name = "attempted_date")
    private LocalDateTime attemptedDate;
}
