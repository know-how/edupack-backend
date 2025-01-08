package com.edupack.omnichannel.email.dto;

import lombok.Data;

@Data
public final class EmailRecipient {

    private RecipientType type;

    private String emailAddress;

    public EmailRecipient() {
    }

    public EmailRecipient(RecipientType type, String emailAddress) {
        this.type = type;
        this.emailAddress = emailAddress;
    }
}
