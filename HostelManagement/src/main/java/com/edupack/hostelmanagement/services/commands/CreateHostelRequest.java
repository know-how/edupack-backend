package com.edupack.hostelmanagement.services.commands;

import com.edupack.hostelmanagement.Models.Enums.HostelRequestStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hostelmanagement.services.commands
 * @Date 28/7/2023
 */
@Data
public class CreateHostelRequest {
    /* Created by knowhow on 28/7/2023 */
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Request type should be provided")
    private String request_type;

    @NotBlank(message = "Request description should be provided")
    private String description;


    @NotBlank(message = "Student should be provided")
    private Long student;

    @NotBlank(message = "Preferred hostel should be provided")
    private Long hostel;

    private Long preferredCategory;
    private LocalDate preferredCheckInDate;
    private LocalDate preferredCheckOutDate;
    private HostelRequestStatus status;
    private String adminNotes;
}
 