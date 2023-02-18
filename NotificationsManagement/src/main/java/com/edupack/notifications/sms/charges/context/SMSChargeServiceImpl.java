package com.edupack.notifications.sms.charges.context;

import com.edupack.commons.exceptions.RecordNotFoundException;
import lombok.val;
import org.springframework.stereotype.Service;

import java.util.Collection;

import static com.edupack.commons.validations.Validations.validate;

/**
 * @author Knowledge Kwaramba
 * @created 24/09/2022 - 08:54
 * @project edupack-gateway
 */

@Service
class SMSChargeServiceImpl implements SMSChargeService {

    private final SMSChargeDao smsChargeDao;

    SMSChargeServiceImpl(SMSChargeDao smsChargeDao) {
        this.smsChargeDao = smsChargeDao;
    }

    @Override
    public Collection<SMSCharge> findAll() {
        return smsChargeDao.findAll();
    }

    @Override
    public SMSCharge findByCurrencyCode(String currencyCode) {
        return smsChargeDao.findByCurrency_Code(currencyCode)
                .orElse(null);
    }

    @Override
    public SMSCharge create(SMSChargeCommand smsChargeContext) {

        validate(smsChargeContext);

        val smsCharge = new SMSCharge();
        smsCharge.setAmount(smsChargeContext.getAmount());
        smsCharge.setCurrency(smsChargeContext.getCurrency());

        return smsChargeDao.save(smsCharge);

    }

    @Override
    public SMSCharge update(SMSChargeCommand smsChargeContext) {

        val smsCharge = smsChargeDao.findById(smsChargeContext.getId())
                .orElseThrow(()-> new RecordNotFoundException("SMS record was not found"));

        smsCharge.setCurrency(smsChargeContext.getCurrency());
        smsCharge.setAmount(smsChargeContext.getAmount());

        return smsChargeDao.save(smsCharge);

    }
}
