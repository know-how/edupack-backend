package com.edupack.finops.models;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "procurement_requisition_record")
public class ProcurementRequisitionRecord extends BaseEntity {

    @Column(nullable = false, unique = true, length = 64)
    private String reference;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(length = 120)
    private String department;

    @Column(precision = 19, scale = 4)
    private BigDecimal amount = BigDecimal.ZERO;

    @Column(nullable = false, length = 32)
    private String status = "PENDING";

    private LocalDate requestDate;

    @Column(length = 500)
    private String notes;
}
