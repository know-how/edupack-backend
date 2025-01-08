package com.edupack.procurement.rfq.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.rfq.services.commands
 * @Date 30/7/2023
 */
@Data
public class CreateRfqLine {
    /* Created by knowhow on 30/7/2023 */

    @JsonIgnore
    private Long id;

    @NotBlank(message = "Rfq header should be provided")
    private Long header;

    @NotBlank(message = "Requisition should be provided")
    private Long requisition;

    @NotBlank(message = "Initial suppier should be provided")
    private Long initial_supplier;

    private Long final_supplier;

    private String comments;

    private String supervisor_comments;
}
 