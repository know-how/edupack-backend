package com.edupack.parameters.country.context;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class CreateCountryCommand {

    @NotBlank(message = "Country name should be provided")
    private String name;

}
