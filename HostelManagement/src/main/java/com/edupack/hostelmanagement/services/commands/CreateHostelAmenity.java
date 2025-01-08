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
public class CreateHostelAmenity {
    /* Created by knowhow on 28/7/2023 */
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Amenity name should be provided")
    private String name;

    @NotBlank(message = "Amenity description should be provided")
    private String description;

    @NotBlank(message = "Amenity availability should be provided")
    private String availability;

    @NotBlank(message = "Amenity location should be provided")
    private String location;

    @NotBlank(message = "Amenity cost should be provided")
    private Double cost;

    @NotBlank(message = "Amenity description should be provided")
    private String rules_and_regulations;

    @NotBlank(message = "Amenity accessibility should be provided")
    private Boolean accessibility;

    @NotBlank(message = "Amenity additional services should be provided")
    private String additional_services;

}
 