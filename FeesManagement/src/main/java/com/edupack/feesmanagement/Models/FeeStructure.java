package com.edupack.feesmanagement.Models;

import com.edupack.admission.Models.AdmissionAcademicYear;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.curriculummanagement.Models.CurriculumProgram;
import com.edupack.feesmanagement.services.commands.CreateFeeStructure;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.feesmanagement.Models
 * @DATE : 06/24/2025
 */
@Entity
@Getter
@Setter
public class FeeStructure extends BaseEntity {


    private String name; // e.g., "Computer Science - Year 1 Fees 2024"

    @ManyToOne(fetch = FetchType.LAZY)
    private CurriculumProgram program;

    @ManyToOne(fetch = FetchType.LAZY)
    private AdmissionAcademicYear admissionAcademicYear;

    @OneToMany(mappedBy = "feeStructure", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<FeeStructureItem> feeStructureItems;

    public static FeeStructure fromCommand(CreateFeeStructure createFeeStructure) {
        if (createFeeStructure == null) {
            return null;
        }
        FeeStructure feeStructure = new FeeStructure();
        feeStructure.update(createFeeStructure);
        return feeStructure;
    }

    public void update(CreateFeeStructure createFeeStructure) {
        this.setName(createFeeStructure.getName());
    }
}
