package com.edupack.financial.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.parameters.enums.DocumentStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.financial.Model
 * @DATE : 06/29/2025
 */
@Entity
@Setter
@Getter
public class FinancialFiscalYear extends BaseEntity {
    @Column(unique = true, nullable = false)
    private String yearName; // e.g., "2024-2025"

    @Temporal(TemporalType.DATE)
    @Column(nullable = false)
    private LocalDate startDate;

    @Temporal(TemporalType.DATE)
    @Column(nullable = false)
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DocumentStatus status; // ACTIVE, CLOSED

}
