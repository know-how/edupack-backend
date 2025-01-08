package com.edupack.procurement.requisition.service.commads;


import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.requisition.service.commads
 * @Date 15/11/2022
 */
@Data
public class CreateRequisitionHistory {
    /* Created by knowhow on 15/11/2022 */
    @JsonIgnore
    private Long id;

    @NotBlank(message = "requisition should be provided")
    private long requisition;

    @NotBlank(message = "Approver should be provided")
    private long approver;

    private String comment;
    private String outcome;
}