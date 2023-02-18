package com.edupack.notifications.email.service;

import com.edupack.notifications.email.dto.SendEmailRequest;
import org.springframework.context.ApplicationEvent;

/**
 * @author Knowledge Kwaramba
 * @created 24/09/2022 - 08:54
 * @project edupack-gateway
 */
public class SendEmailEvent extends ApplicationEvent {
    /**
     * Create a new {@code ApplicationEvent}.
     *
     * @param source the object on which the event initially occurred or with
     *               which the event is associated (never {@code null})
     */
    public SendEmailEvent(SendEmailRequest source) {
        super(source);
    }
}
