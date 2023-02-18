package com.edupack.usermanager.user.service.create;

import com.edupack.usermanager.user.model.User;
import org.springframework.context.ApplicationEvent;

/**
 * @author Knowledge Kwaramba
 * @created 24/09/2022 - 08:54
 * @project edupack-gateway
 */
public class NewUserEvent extends ApplicationEvent {
    public NewUserEvent(User persistedUser, String password) {
        super(persistedUser);
    }
}
