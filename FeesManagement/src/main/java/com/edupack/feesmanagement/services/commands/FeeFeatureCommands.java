package com.edupack.feesmanagement.services.commands;

import lombok.Data;

import java.time.LocalDate;

@Data
public class FeeFeatureCommands {
    @Data
    public static class CreateStudentDiscount {
        private Long id;
        private Long studentId;
        private Long discountId;
        private Long academicYearId;
        private String reason;
    }

    @Data
    public static class CreateFeeWaiver {
        private Long id;
        private Long studentId;
        private Long feeStructureItemId;
        private java.math.BigDecimal amount;
        private String reason;
    }

    @Data
    public static class UpdateFeeStatus {
        private String status;
        private String reason;
    }
}
