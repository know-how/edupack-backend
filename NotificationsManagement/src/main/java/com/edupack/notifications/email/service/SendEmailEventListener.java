package com.edupack.notifications.email.service;

import com.edupack.notifications.email.dto.SendEmailRequest;
import lombok.val;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

/**
 * @author Knowledge Kwaramba
 * @created 24/09/2022 - 08:54
 * @project edupack-gateway
 */

@Component
public class SendEmailEventListener implements ApplicationListener<SendEmailEvent> {

    private final NotificationService notificationService;

    public SendEmailEventListener(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @Override
    public void onApplicationEvent(SendEmailEvent event) {

        val sendEmailRequest = (SendEmailRequest) event.getSource();

        notificationService.sendEmail(sendEmailRequest);

    }
}
