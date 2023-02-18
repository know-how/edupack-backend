package com.edupack.notifications.sms.spi;

import com.edupack.notifications.sms.domain.context.SentSMS;

/**
 * @author Knowledge Kwaramba
 * @created 24/09/2022 - 08:54
 * @project edupack-gateway
 */

public interface SMSSendingFacade {
    SentSMS sent(SendSMSContext sendSMSContext);
}