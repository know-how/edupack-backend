package com.edupack.feesmanagement.Models;

import com.edupack.admission.Models.AdmissionAcademicYear;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.curriculummanagement.Models.CurriculumProgram;
import com.edupack.feesmanagement.Models.Enums.FeeStructureStatus;
import com.edupack.feesmanagement.Models.Enums.StudentCategory;
import com.edupack.feesmanagement.services.commands.CreateFeeStructure;
import com.edupack.parameters.currency.context.Models.SystemCurrency;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Entity
@Getter
@Setter
@Table(uniqueConstraints = @UniqueConstraint(name = "uk_fee_structure_identity",
        columnNames = {"program_id", "admission_academic_year_id", "year_of_study", "student_category", "currency_id", "structure_version"}))
public class FeeStructure extends BaseEntity {

    private String name;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    private CurriculumProgram program;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    private AdmissionAcademicYear admissionAcademicYear;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "currency_id")
    private SystemCurrency currency;

    @Column(name = "year_of_study", nullable = false)
    private Integer yearOfStudy = 1;

    @Enumerated(EnumType.STRING)
    @Column(name = "student_category", nullable = false, length = 30)
    private StudentCategory studentCategory = StudentCategory.LOCAL;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FeeStructureStatus status = FeeStructureStatus.DRAFT;

    @Column(name = "structure_version", nullable = false)
    private Integer structureVersion = 1;

    @Column(name = "effective_from")
    private LocalDate effectiveFrom;

    @Column(name = "effective_to")
    private LocalDate effectiveTo;

    @JsonIgnore
    @OneToMany(mappedBy = "feeStructure", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<FeeStructureItem> feeStructureItems;

    @JsonProperty("program")
    public Map<String, Object> programSummary() {
        if (program == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", program.getId());
        map.put("name", program.getName());
        map.put("code", program.getCode());
        map.put("label", program.getName() + " (" + program.getCode() + ")");
        map.put("duration", program.getDuration());
        return map;
    }

    @JsonProperty("admissionAcademicYear")
    public Map<String, Object> academicYearSummary() {
        if (admissionAcademicYear == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", admissionAcademicYear.getId());
        String yearLabel = admissionAcademicYear.getYear() == null ? null : String.valueOf(admissionAcademicYear.getYear().getYear());
        map.put("name", yearLabel);
        map.put("label", yearLabel);
        map.put("year", admissionAcademicYear.getYear());
        map.put("semesterStart", admissionAcademicYear.getSemesterStart());
        map.put("semesterEnd", admissionAcademicYear.getSemesterEnd());
        return map;
    }

    @JsonProperty("currency")
    public Map<String, Object> currencySummary() {
        if (currency == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", currency.getId());
        map.put("code", currency.getCode());
        map.put("label", currency.getName() + " (" + currency.getCode() + ")");
        map.put("name", currency.getName());
        map.put("symbol", currency.getSymbol());
        return map;
    }

    @Transient
    public String getDisplayStatus() {
        return status == null ? "DRAFT" : status.name();
    }

    @Transient
    @JsonProperty("totalAmount")
    public java.math.BigDecimal getTotalAmount() {
        if (feeStructureItems == null) return java.math.BigDecimal.ZERO;
        return feeStructureItems.stream()
                .filter(i -> i != null && !i.isDeleted() && i.getAmount() != null)
                .map(FeeStructureItem::getAmount)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
    }

    public static FeeStructure fromCommand(CreateFeeStructure createFeeStructure) {
        if (createFeeStructure == null) return null;
        FeeStructure feeStructure = new FeeStructure();
        feeStructure.update(createFeeStructure);
        return feeStructure;
    }

    public void update(CreateFeeStructure createFeeStructure) {
        this.setName(createFeeStructure.getName());
        this.setYearOfStudy(createFeeStructure.getYearOfStudy() == null ? 1 : createFeeStructure.getYearOfStudy());
        this.setStudentCategory(createFeeStructure.getStudentCategory() == null
                ? StudentCategory.LOCAL : createFeeStructure.getStudentCategory());
        this.setEffectiveFrom(createFeeStructure.getEffectiveFrom());
        this.setEffectiveTo(createFeeStructure.getEffectiveTo());
    }
}
