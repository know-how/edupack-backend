package com.edupack.notifications.email.service;

import com.edupack.notifications.email.dto.SendEmailRequest;
import com.edupack.notifications.email.dto.SendEmailResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;

@FeignClient(name = "notifications-service", url = "${notifications-service.url}")
public interface NotificationService {

    @PostMapping("/v2/send-email")
    SendEmailResponse sendEmail(SendEmailRequest sendEmailRequest);

}
