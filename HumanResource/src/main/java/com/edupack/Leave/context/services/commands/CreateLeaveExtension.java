package com.edupack.Leave.context.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Leave.context.services.commands
 * @Date 20/09/2023
 */
@Data
public class CreateLeaveExtension {
    @JsonIgnore
    private Long id;
}
