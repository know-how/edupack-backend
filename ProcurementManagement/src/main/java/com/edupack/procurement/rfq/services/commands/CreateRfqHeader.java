package com.edupack.procurement.rfq.services.commands;

import com.edupack.procurement.rfq.Models.Enums.RfqStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.validation.constraints.NotBlank;
import java.util.Date;
import java.util.List;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.rfq.services.commands
 * @Date 30/7/2023
 */
@Data
public class CreateRfqHeader {
    /* Created by knowhow on 30/7/2023 */

    @JsonIgnore
    private Long id;

    @NotBlank(message = "Rfq number should be provided")
    private String rfq_number;

    @NotBlank(message = "Currency should be provided")
    private Long currency;

    @NotBlank(message = "Created by should be provided")
    private Long created_by;

    @NotBlank(message = "Rfq status should be provided")
    private RfqStatus status;

    @NotBlank(message = "Category should be provided")
    private Long category;

    @NotBlank(message = "Description by should be provided")
    private String description;

    @NotBlank(message = "List of requisitions by should be provided")
    private  List<Long> requisitions;

    @CreationTimestamp
    @Column
    // @Temporal(TemporalType.TIMESTAMP)
    @JsonFormat(timezone = "Africa/Harare", locale = "en_ZW", shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    @NotBlank(message = "Opening date should be provided")
    private LocalDate openingDate;

    @CreationTimestamp
    @Column
    // @Temporal(TemporalType.TIMESTAMP)
    @JsonFormat(timezone = "Africa/Harare", locale = "en_ZW", shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    @NotBlank(message = "Closing should be provided")
    private LocalDate closingDate;
}
 