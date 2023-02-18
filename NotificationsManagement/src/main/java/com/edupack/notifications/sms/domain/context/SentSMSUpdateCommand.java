package com.edupack.notifications.sms.domain.context;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author Knowledge Kwaramba
 * @created 24/09/2022 - 08:54
 * @project edupack-gateway
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SentSMSUpdateCommand {

    private String smsReference;

    private SMSStatus deliveryStatus;

    private String providerReference;

}
