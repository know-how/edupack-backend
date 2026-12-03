package com.edupack.usermanager.user.service.commands;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.ArrayList;
import java.util.List;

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

    @Builder.Default
    @NotEmpty(message = "At least one group should be provided")
    private List<Long> groupIds = new ArrayList<>();

    // private long employee;

    // The ID of the source entity (e.g., the ID of the AdmissionStudent or
    // HumanResourceEmployee)
    private Long sourceId;

    // The type of the source entity
    private String sourceType; // "STUDENT", "EMPLOYEE", "SUPPLIER"

}
