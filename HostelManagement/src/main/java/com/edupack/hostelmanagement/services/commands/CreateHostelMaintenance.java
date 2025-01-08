package com.edupack.hostelmanagement.services.commands;

import com.edupack.hostelmanagement.Models.HostelDetail;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hostelmanagement.services.commands
 * @Date 28/7/2023
 */
@Data
public class CreateHostelMaintenance {
    /* Created by knowhow on 28/7/2023 */

    @JsonIgnore
    private Long id;

    @NotBlank(message = "Description should be provided")
    private String description;

    @NotBlank(message = "Status should be provided")
    private String status;

    @NotBlank(message = "Assigned to should be provided")
    private String assignedTo;

    @NotBlank(message = "Hostel should be provided")
    private HostelDetail hostel;
}
 