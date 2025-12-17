package com.edupack.usermanager.role.services.commands;

import lombok.Data;
import java.util.List;

@Data
public class CreateRoleCommand {
    private String name;
    private String description;
    private List<Long> authorityIds;
}
