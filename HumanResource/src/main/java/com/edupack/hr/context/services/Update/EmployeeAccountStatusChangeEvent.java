package com.edupack.hr.context.services.Update;

import com.edupack.hr.context.models.HumanResourceEmployee;
import org.springframework.context.ApplicationEvent;

/**
 * @author Knowhow
 * @created 21/09/2020 - 14:57
 * @project edupack-gateway
 */
public class EmployeeAccountStatusChangeEvent extends ApplicationEvent {
    public EmployeeAccountStatusChangeEvent(HumanResourceEmployee updatedEmployee) {
        super(updatedEmployee);
    }
}
