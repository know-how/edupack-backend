package com.edupack.hostelmanagement.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;
import java.util.Date;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hostelmanagement.services.commands
 * @Date 28/7/2023
 */
@Data
public class CreateHostelHistory {
    /* Created by knowhow on 28/7/2023 */

    @JsonIgnore
    private Long id;

    @NotBlank(message = "Check in date should be provided")
    private LocalDate checkInDate;

    @NotBlank(message = "Check out date should be provided")
    private LocalDate checkoutDate;

    @NotBlank(message = "Hostel room should be provided")
    private long room;

    @NotBlank(message = "Student should be provided")
    private long student;
}
 