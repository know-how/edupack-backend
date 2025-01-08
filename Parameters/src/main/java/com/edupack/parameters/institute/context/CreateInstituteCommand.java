package com.edupack.parameters.institute.context;

import com.edupack.parameters.institute.enums.SchoolType;
import lombok.Data;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.parameters.institute.context
 * @Date 9/11/2022
 */
@Data
public class CreateInstituteCommand {
    /* Created by knowhow on 9/11/2022 */

    @NotBlank(message = "School name should be provided")
    private String name;

    @NotBlank(message = "School type should be provided")
    private SchoolType type;

    @NotBlank(message = "School email should be provided")
    @Email(message = "A valid school email should be provided")
    private String email;

    @NotBlank(message = "School telephone number should be provided")
    private String telephone;

    @NotBlank(message = "School moto should be provided")
    private String moto;

    @NotBlank(message = "School vision should be provided")
    private String vision;
}
 