package com.edupack.financialcore.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "fiscal_period")
@Data
@EqualsAndHashCode(callSuper = true)
public class FiscalPeriod extends BaseEntity {

    @Column(name = "fiscal_year_id", nullable = false)
    private Long fiscalYearId;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(nullable = false, length = 20)
    private String status = "OPEN";

    @Column(name = "locked_by", length = 255)
    private String lockedBy;

    @Column(name = "locked_date")
    private LocalDateTime lockedDate;
}
