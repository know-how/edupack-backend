package com.edupack.procurement.comparative.service.commads;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.comparative.service.commads
 * @Date 15/8/2023
 */
@Data
public class CreateComparativeSchedule {
    /* Created by knowhow on 15/8/2023 */
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Rfq header should be provided")
    private Long header;

    @NotBlank(message = "Stage should be provided")
    private Long stage;

    private List<Long> supplierQuotation;
}
 