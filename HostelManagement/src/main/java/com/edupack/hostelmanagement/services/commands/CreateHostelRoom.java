package com.edupack.hostelmanagement.services.commands;

import com.edupack.hostelmanagement.Models.Enums.RoomCondition;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotBlank;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hostelmanagement.services.commands
 * @Date 28/7/2023
 */
@Data
public class CreateHostelRoom {
    /* Created by knowhow on 28/7/2023 */

    @JsonIgnore
    private Long id;

    @NotBlank(message = "Room number should be provided")
    private String room_number;

    @NotBlank(message = "Room capacity should be provided")
    private Integer capacity;

    @NotBlank(message = "Room availability should be provided")
    private Boolean availability;

    @NotBlank(message = "Room price should be provided")
    private Double price;

    @NotBlank(message = "Hostel should be provided")
    private long hostel;

    @Enumerated(EnumType.STRING)
    @NotBlank(message = "Room condition should be provided")
    private RoomCondition condition;

    @NotBlank(message = "Room category should be provided")
    private long category;
}
 