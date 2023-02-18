package com.edupack.notifications.sms.domain.context;

/**
 * @author Knowledge Kwaramba
 * @created 24/09/2022 - 08:54
 * @project edupack-gateway
 */
public enum SMSStatus {

    SENT_AND_DELIVERED,
    SENT_AND_PENDING,
    SENT_AND_FAILED,
    SENT_AND_UNKNOWN,
    NOT_SENT


}
