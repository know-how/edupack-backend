package com.edupack.notifications.sms.domain.context;

import com.edupack.commons.jpa.BaseEntity;
import com.edupack.notifications.sms.spi.SendSMSContext;
import com.edupack.notifications.sms.domain.context.SMSStatus;
import lombok.*;
import lombok.extern.slf4j.Slf4j;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Getter
@Setter
@Slf4j
public class SentSMS extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private String destination;

    private String originator;

    private String messageText;

    @Enumerated(EnumType.STRING)
    private SMSStatus deliveryStatus;

    private LocalDateTime messageDate;

    @Column(nullable = false)
    private String smsReference;

    private String providerReference;

    private int updateCount;

    @PreUpdate
    public void execute() {

        if (updateCount <= 12) {
            deliveryStatus = SMSStatus.SENT_AND_UNKNOWN;
        }

        updateCount++;

    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        SentSMS sentSMS = (SentSMS) o;
        return id == sentSMS.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), id);
    }

    static SentSMS fromCommand(SendSMSContext smsCreationCommand) {

        if (smsCreationCommand == null) {
            return null;
        }
        SentSMS sentSMS = new SentSMS();
        sentSMS.setDestination(smsCreationCommand.getDestination());
        sentSMS.setOriginator(smsCreationCommand.getOriginator());
        sentSMS.setMessageText(smsCreationCommand.getMessageText());
        sentSMS.deliveryStatus = SMSStatus.NOT_SENT;
        sentSMS.messageDate = LocalDateTime.now();
        sentSMS.smsReference = SmsTransactionReferenceNumberGenerator.generate();

        return sentSMS;
    }

    void update(SentSMSUpdateCommand sentSMSUpdateCommand) {
        this.providerReference = sentSMSUpdateCommand.getProviderReference();
        this.deliveryStatus = sentSMSUpdateCommand.getDeliveryStatus();
    }

}
