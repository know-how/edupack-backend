package com.edupack.paymentplan.services;

import com.edupack.paymentplan.Model.PaymentPlanConfig;
import com.edupack.paymentplan.Model.PaymentPlanMessageTemplate;
import com.edupack.paymentplan.Model.PaymentPlanTariff;
import com.edupack.paymentplan.services.commands.CreateTariffCommand;
import com.edupack.paymentplan.services.commands.UpdateConfigCommand;
import com.edupack.paymentplan.services.commands.UpdateMessageTemplateCommand;
import com.edupack.paymentplan.services.commands.UpdateTariffCommand;

import java.util.List;

public interface PaymentPlanSettingsService {

    List<PaymentPlanTariff> listTariffs();

    PaymentPlanTariff createTariff(CreateTariffCommand command);

    PaymentPlanTariff updateTariff(Long id, UpdateTariffCommand command);

    void deleteTariff(Long id);

    PaymentPlanConfig getConfig();

    PaymentPlanConfig updateConfig(UpdateConfigCommand command);

    PaymentPlanMessageTemplate getMessageTemplate();

    PaymentPlanMessageTemplate updateMessageTemplate(UpdateMessageTemplateCommand command);
}
