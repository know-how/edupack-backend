//package com.edupack.Payroll.context.Models;
//
//import com.edupack.Payroll.context.services.commands.CreateDeductionType;
//import com.edupack.commons.jpa.Models.BaseEntity;
//import jakarta.persistence.Entity;
//import jakarta.persistence.GeneratedValue;
//import jakarta.persistence.GenerationType;
//import jakarta.persistence.Id;
//import lombok.*;
//
///**
// * @Author : Knowleldge Kwaramba
// * @Project : edupack-backend
// * @Package : com.edupack.Payroll.context.Models
// * @DATE : 01/22/2025
// */
//@Getter
//@Setter
//@NoArgsConstructor
//@AllArgsConstructor
//@Builder
//@Entity
//public class HumanResourcePayrollDeductionType extends BaseEntity {
//
//    private String deductionName;
//
//    private String description;
//
//    private Boolean isTaxable;
//
//    public static HumanResourcePayrollDeductionType fromCommand(CreateDeductionType createDeductionType) {
//        if (createDeductionType == null) {
//            return null;
//        }
//        HumanResourcePayrollDeductionType deductionType = new HumanResourcePayrollDeductionType();
//        deductionType.update(createDeductionType);
//        return deductionType;
//    }
//
//    public void update(CreateDeductionType createDeductionType) {
//        this.setDeductionName(createDeductionType.getDeductionName());
//        this.setDescription(createDeductionType.getDescription());
//        this.setIsTaxable(createDeductionType.getIsTaxable());
//    }
//}
