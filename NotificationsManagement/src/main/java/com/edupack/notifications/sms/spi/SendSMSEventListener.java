package com.edupack.notifications.sms.spi;

import lombok.val;
import org.springframework.context.ApplicationListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * @author Knowledge Kwaramba
 * @created 24/09/2022 - 08:54
 * @project edupack-gateway
 */

@Component
class  SendSMSEventListener implements ApplicationListener<SendSMSEvent> {

    private final SMSSendingFacade smsSendingFacade;

    SendSMSEventListener(SMSSendingFacade smsSendingFacade) {

        this.smsSendingFacade = smsSendingFacade;
    }

    @Override
    @Async
    public void onApplicationEvent(SendSMSEvent event) {

        val context = (SendSMSContext) event.getSource();
        smsSendingFacade.sent(context);

    }
}
