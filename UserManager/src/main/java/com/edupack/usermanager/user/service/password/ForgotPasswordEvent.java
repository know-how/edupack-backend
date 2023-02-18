package com.edupack.usermanager.user.service.password;

import com.edupack.usermanager.user.model.Token;
import org.springframework.context.ApplicationEvent;

/**
 * @author Knowledge Kwaramba
 * @created 24/09/2022 - 08:54
 * @project edupack-gateway
 */
public class ForgotPasswordEvent extends ApplicationEvent {

    public ForgotPasswordEvent(Token persistedToken) {
        super(persistedToken);
    }
}
