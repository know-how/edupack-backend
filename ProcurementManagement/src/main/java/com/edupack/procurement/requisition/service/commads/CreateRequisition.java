package com.edupack.procurement.requisition.service.commads;

import com.edupack.procurement.utilities.Enum.RequestStatus;
import com.edupack.procurement.utilities.Enum.RequestType;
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
public class CreateRequisition {
    /* Created by knowhow on 15/11/2022 */

    @JsonIgnore
    private Long id;

    @NotBlank(message = "Item Name should be provided")
    private String name;

    @NotBlank(message = "Initiator emloyee Name should be provided")
    private Long employee;

    @NotBlank(message = "Item description should be provided")
    private String description;

    @NotBlank(message = "Request type should be provided eg Direct/ Indirect")
    private RequestType type;

    @NotBlank(message = "request currency should be provided")
    private long currency;

    @NotBlank(message = "request category should be provided")
    private long category;


    @NotBlank(message = "Reason should be provided")
    private String reason;

    @NotBlank(message = "quantity should be provided")
    private Double quantity;

    @NotBlank(message = "Item cost should be provided")
    private Double unit_cost;

    @NotBlank(message = "Item unit should be provided")
    private long unit;

@NotBlank(message = "department should be provided")
    private long department;


    private RequestStatus status;

    private String attachment_file;
}
 