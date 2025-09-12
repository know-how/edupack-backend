package com.edupack.usermanager.user.service.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Data
public class UpdateUserCommand {

    @JsonIgnore
    private long id;

    @JsonIgnore
    private String username;

    @NotBlank(message = "Email should be provided")
    @Email(message = "A valid email should be provided")
    private String email;


}
