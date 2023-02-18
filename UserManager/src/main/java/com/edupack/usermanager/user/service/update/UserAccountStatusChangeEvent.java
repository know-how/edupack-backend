package com.edupack.usermanager.user.service.update;

import com.edupack.usermanager.user.model.User;
import org.springframework.context.ApplicationEvent;

/**
 * @author Knowledge Kwaramba
 * @created 24/09/2022 - 08:54
 * @project edupack-gateway
 */
public class UserAccountStatusChangeEvent extends ApplicationEvent {
    public UserAccountStatusChangeEvent(User updatedUser) {
        super(updatedUser);
    }
}
