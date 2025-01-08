package com.edupack.parameters.edupackaccount.context;

import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotNull;

@Data
@EqualsAndHashCode(callSuper = true)
public class UpdateSchoolAccountCommand extends CreateSchoolAccountCommand {

    @NotNull(message = "Edupack account id should be provided")
    private Long id;

}
