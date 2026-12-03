package com.edupack.billing.services.commands;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateStudentAccountCommand {

    private Long studentId;

    private Long campusId;

    private String currency = "USD";

    private BigDecimal creditLimit;
}
