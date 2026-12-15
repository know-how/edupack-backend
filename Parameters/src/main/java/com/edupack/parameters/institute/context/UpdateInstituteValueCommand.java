package com.edupack.parameters.institute.context;

import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotNull;

@Data
@EqualsAndHashCode(callSuper = true)
public class UpdateInstituteValueCommand extends CreateInstituteValueCommand {

    @NotNull(message = "Value id should be provided")
    private Long id;
}
