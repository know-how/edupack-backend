package com.edupack.notifications.sms.domain.context;


import com.edupack.commons.jpa.BaseDao;
import com.edupack.notifications.sms.domain.context.SentSMS;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

interface SentSMSDao extends BaseDao<SentSMS> {

    Page<SentSMS> findByDeliveryStatus(SMSStatus deliveryStatus, Pageable pageable);

    Optional<SentSMS> findBySmsReference(String smsReference);

}
