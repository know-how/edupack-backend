package com.edupack.usermanager.group.service;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

@Data
public class CreateGroupCommand {

    @NotBlank(message = "Group name should be provided")
    private String name;

    private List<Long> routeIds;

}
