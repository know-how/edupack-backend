package com.edupack.notifications.sms.domain.context;

import com.edupack.commons.service.DomainService;
import com.edupack.notifications.sms.spi.SendSMSContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

public interface SentSMSService extends DomainService<SentSMS, SendSMSContext, SentSMSUpdateCommand> {

    Page<SentSMS> findByStatus(SMSStatus sentAndPending, PageRequest of);
}
