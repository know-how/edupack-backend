package com.edupack.hr.ApiControllers;

import com.edupack.hr.context.services.HumanResourceDesignationService;
import io.swagger.annotations.Api;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.ApiControllers
 * @Date 14/11/2022
 */
@RestController
@Api(value = "Human Resource Employee designation")
@RequestMapping("/v1/hr/employee")
public class EmployeeDesignationController {
    /* Created by knowhow on 14/11/2022 */

    private final HumanResourceDesignationService humanResourceDesignationService;

    public EmployeeDesignationController(HumanResourceDesignationService humanResourceDesignationService) {
        this.humanResourceDesignationService = humanResourceDesignationService;
    }
}
 