package com.edupack.hostelmanagement.services.commands;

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
public class CreateHostelComment {
    /* Created by knowhow on 28/7/2023 */

    @JsonIgnore
    private Long id;

    @NotBlank
    private String message;


    @NotBlank(message = "Student should be provided")
    private long student;

    @NotBlank(message = "Hostel name should be provided")
    private long hostel;
}
 