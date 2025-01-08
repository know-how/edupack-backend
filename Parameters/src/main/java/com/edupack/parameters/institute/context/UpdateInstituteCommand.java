package com.edupack.parameters.institute.context;

import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotNull;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.parameters.institute.context
 * @Date 9/11/2022
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class UpdateInstituteCommand extends CreateInstituteCommand{
    /* Created by knowhow on 9/11/2022 */

    @NotNull(message = "School id should be provided")
    private Long id;
}
 