package com.edupack.feesmanagement.Models;

import com.edupack.admission.Models.AdmissionAcademicYear;
import com.edupack.admission.Models.AdmissionProgram;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.feesmanagement.Models.Enums.Frequency;
import com.edupack.feesmanagement.services.commands.CreateFeeComponent;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.feesmanagement.Models
 * @DATE : 04/26/2025
 */
@Entity
@Getter
@Setter
public class FeeComponent extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private FeeType feeType;

    @ManyToOne
    private AdmissionAcademicYear admissionAcademicYear;

    @ManyToOne
    private AdmissionProgram admissionProgram;

    @Column(nullable = false)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    private Frequency frequency;

    private Boolean isOptional;

    public static Frequency fromCommand(CreateFeeComponent createFeeComponent){
        if (createFeeComponent == null) return null;
        FeeComponent feeComponent = new FeeComponent();
        feeComponent.update(createFeeComponent);
        return feeComponent.getFrequency();
    }

    public void update(CreateFeeComponent createFeeComponent){
        this.setAmount(createFeeComponent.getAmount());
    }
}
