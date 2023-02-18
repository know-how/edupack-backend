package com.edupack.notifications.sms.domain.context;

import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.notifications.sms.spi.SendSMSContext;
import lombok.val;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import static com.edupack.commons.validations.Validations.validate;

/**
 * @author Knowledge Kwaramba
 * @created 24/09/2022 - 08:54
 * @project edupack-gateway
 */

@Service
class SentSMSServiceImpl extends DomainServiceImpl<SentSMS, SendSMSContext, SentSMSUpdateCommand> implements SentSMSService {

    private final SentSMSDao sentSMSDao;

    SentSMSServiceImpl(SentSMSDao sentSMSDao) {
        super(sentSMSDao);
        this.sentSMSDao = sentSMSDao;
    }

    @Override
    protected Class<SentSMS> getEntityClass() {
        return SentSMS.class;
    }

    @Override
    public SentSMS create(SendSMSContext createDto) {

        validate(createDto);

        val sms = SentSMS.fromCommand(createDto);

        return sentSMSDao.save(sms);
    }

    @Override
    public SentSMS update(SentSMSUpdateCommand updateDto) {

        validate(updateDto);

        val sms = sentSMSDao.findBySmsReference(updateDto.getSmsReference())
                .orElseThrow(()-> new RecordNotFoundException("Sent SMS record was not found."));

        sms.update(updateDto);

        return sentSMSDao.save(sms);
    }

    @Override
    public Page<SentSMS> findByStatus(SMSStatus status, PageRequest pageRequest) {
        return sentSMSDao.findByDeliveryStatus(status, pageRequest);
    }
}
