package com.edupack.notifications.sms.charges.context;

import java.util.Collection;

/**
 * @author Knowledge Kwaramba
 * @created 24/09/2022 - 08:54
 * @project edupack-gateway
 */
public interface SMSChargeService {

    Collection<SMSCharge> findAll();

    SMSCharge findByCurrencyCode(String currencyCode);

    SMSCharge create(SMSChargeCommand smsChargeContext);

    SMSCharge update(SMSChargeCommand smsChargeContext);

}
