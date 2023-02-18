package com.edupack.notifications.email.service;

import java.util.Collection;

public interface EmailSender {

    void sendEmail(Collection<String> recipientEmail, EmailMessageTransporter emailMessageTransporter);

    void sendEmail(String recipientEmail, EmailMessageTransporter emailMessageTransporter);

}
