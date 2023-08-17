package com.edupack.procurement.comparative.service.commads;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import javax.validation.constraints.NotBlank;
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

    @NotBlank(message = "Quoted amount should be provided")
    private Double amount_quotedADouble;

    @NotBlank(message = "Rfq header should be provided")
    private Long header;

    @NotBlank(message = "Quotation validity should be provided")
    private String quote_validity;

    @NotBlank(message = "Payment terms should be provided")
    private String payment_terms;

    @NotBlank(message = "Quotation validity should be provided")
    private String delivery_period;

    @NotBlank(message = "Does required specs met")
    private String has_SPECS;

    @NotBlank(message = "Check if has Tax clearance validity should be provided")
    private Boolean has_TAX;

    @NotBlank(message = "Check if has PRAZ validity should be provided")
    private Boolean has_PRAZ;

    @NotBlank(message = "Check if has VAT should be provided")
    private Boolean has_VAT;

    private List<Long> supplier;
}
 