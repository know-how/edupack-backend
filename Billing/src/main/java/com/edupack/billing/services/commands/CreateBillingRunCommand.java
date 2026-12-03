package com.edupack.billing.services.commands;

import lombok.Data;

import java.time.LocalDate;
import java.util.Map;

@Data
public class CreateBillingRunCommand {

    private String runName;

    /** TUITION | HOSTEL | REGISTRATION | GRADUATION | LIBRARY | MANUAL | ALL */
    private String runType = "ALL";

    private Long fiscalYearId;

    private Long academicYearId;

    private Long programId;

    private LocalDate runDate;

    private Long operatorId;

    private Map<String, Object> parametersJson;
}
