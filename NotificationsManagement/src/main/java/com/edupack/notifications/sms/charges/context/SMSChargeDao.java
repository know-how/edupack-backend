package com.edupack.notifications.sms.charges.context;

import com.edupack.commons.jpa.BaseDao;

import java.util.Optional;

/**
 * @author Knowledge Kwaramba
 * @created 24/09/2022 - 08:54
 * @project edupack-gateway
 */
interface SMSChargeDao extends BaseDao<SMSCharge> {

    Optional<SMSCharge> findByCurrency_Code(String currencyCode);

}
