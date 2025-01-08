package com.edupack.usermanager.accesscontrol.accessRoutes.service.command;


import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.util.List;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.usermanager.accesscontrol.authorities.service
 * @Date 01/12/2023
 */
@Data
public class CreateRoute {
    @JsonIgnore
    private Long id;
    private String name;
    private String path;
}
