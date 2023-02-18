package com.edupack.usermanager.user.service.create;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.edupack.usermanager.user.model.Gender;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Email;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreateUserCommand {

    @NotBlank(message = "Username should be provided")
    private String username;

    @NotBlank(message = "Email should be provided")
    @Email(message = "A valid email should be provided")
    private String email;

    @Min(value = 1, message = "A valid group should be provided")
    private long groupId;

    private long employee;

}
