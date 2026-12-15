package com.edupack.parameters.institute.context;

import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotNull;

@Data
@EqualsAndHashCode(callSuper = true)
public class UpdateAccreditationCommand extends CreateAccreditationCommand {

    @NotNull(message = "Accreditation id should be provided")
    private Long id;
}
