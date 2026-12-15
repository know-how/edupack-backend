package com.edupack.parameters.institute.context;

import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotNull;

@Data
@EqualsAndHashCode(callSuper = true)
public class UpdateLegalEntityCommand extends CreateLegalEntityCommand {

    @NotNull(message = "Legal entity id should be provided")
    private Long id;
}
