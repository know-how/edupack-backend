package com.edupack.notifications.email.service;

import com.edupack.notifications.email.dto.*;
import lombok.extern.log4j.Log4j2;
import lombok.val;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Collections;

import static java.util.stream.Collectors.toSet;

@Log4j2
@Component
public class EmailSenderImpl implements EmailSender {

    private final NotificationService notificationService;

    @Value("${emails.from.name}")
    private String emailFrom;

    @Value("${system.name}")
    private String systemName;

    public EmailSenderImpl(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @Override
    public void sendEmail(Collection<String> recipientEmails, EmailMessageTransporter emailMessageTransporter) {

        SendEmailRequest sendEmailRequest = new SendEmailRequest();

        val recipients = recipientEmails.parallelStream()
                .map(email -> {
                    EmailRecipient emailRecipient = new EmailRecipient();
                    emailRecipient.setType(RecipientType.TO);
                    emailRecipient.setEmailAddress(email);
                    return emailRecipient;
                }).collect(toSet());

        sendEmailRequest.setEmailRecipients(recipients);

        val body = new Body();
        body.setMessage(emailMessageTransporter.getMessage());
        sendEmailRequest.setBody(body);

        val subject = new Subject();
        subject.setValue(emailMessageTransporter.getSubject());
        sendEmailRequest.setSubject(subject);
        sendEmailRequest.setFrom(emailFrom);
        sendEmailRequest.setEmailFromHeader(systemName);
        notificationService.sendEmail(sendEmailRequest);

    }

    @Override
    public void sendEmail(String recipientEmail, EmailMessageTransporter emailMessageTransporter) {
        sendEmail(Collections.singleton(recipientEmail), emailMessageTransporter);
    }
}
