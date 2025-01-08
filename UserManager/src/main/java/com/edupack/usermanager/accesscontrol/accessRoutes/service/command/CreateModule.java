package com.edupack.usermanager.accesscontrol.accessRoutes.service.command;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.usermanager.accesscontrol.accessRoutes.service.command
 * @DATE : 12/28/2024
 */
@Data
public class CreateModule {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Module name should be included")
    private String name;

    private List<CreateRoute>  routes;
}
