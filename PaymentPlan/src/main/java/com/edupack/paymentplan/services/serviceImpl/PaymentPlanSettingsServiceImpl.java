package com.edupack.paymentplan.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.paymentplan.Model.PaymentPlanConfig;
import com.edupack.paymentplan.Model.PaymentPlanMessageTemplate;
import com.edupack.paymentplan.Model.PaymentPlanTariff;
import com.edupack.paymentplan.Repositories.ConfigRepository;
import com.edupack.paymentplan.Repositories.TariffRepository;
import com.edupack.paymentplan.Repositories.TemplateRepository;
import com.edupack.paymentplan.services.PaymentPlanSettingsService;
import com.edupack.paymentplan.services.commands.CreateTariffCommand;
import com.edupack.paymentplan.services.commands.UpdateConfigCommand;
import com.edupack.paymentplan.services.commands.UpdateMessageTemplateCommand;
import com.edupack.paymentplan.services.commands.UpdateTariffCommand;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PaymentPlanSettingsServiceImpl implements PaymentPlanSettingsService {

    private static final int DEFAULT_NUMBER_OF_PLANS = 1;
    private static final int DEFAULT_FIRST_NOTICE_DAYS = 7;
    private static final int DEFAULT_SECOND_NOTICE_DAYS = 14;
    private static final int DEFAULT_SUMMON_DAYS = 30;

    private final TariffRepository tariffRepository;
    private final ConfigRepository configRepository;
    private final TemplateRepository templateRepository;

    @Override
    @Transactional(readOnly = true)
    public List<PaymentPlanTariff> listTariffs() {
        return tariffRepository.findAll(Sort.by(Sort.Direction.ASC, "tariffCode"));
    }

    @Override
    public PaymentPlanTariff createTariff(CreateTariffCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Tariff payload is required");
        }
        String tariffCode = requireText(command.tariffCode(), "Tariff code is required");
        if (tariffRepository.existsByTariffCodeIgnoreCase(tariffCode)) {
            throw new InvalidRequestException("A tariff with code " + tariffCode + " already exists");
        }
        validateAmount(command.minAmount());
        validatePeriod(command.maxPeriod());

        PaymentPlanTariff tariff = new PaymentPlanTariff();
        tariff.setTariffCode(tariffCode);
        tariff.setTariffName(requireText(command.tariffName(), "Tariff name is required"));
        tariff.setMinAmount(command.minAmount());
        tariff.setMaxPeriod(command.maxPeriod());
        tariff.setActive(true);
        tariff.setDeleted(false);
        return tariffRepository.save(tariff);
    }

    @Override
    public PaymentPlanTariff updateTariff(Long id, UpdateTariffCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Tariff payload is required");
        }
        PaymentPlanTariff tariff = requireTariff(id);
        if (command.tariffCode() != null) {
            String tariffCode = requireText(command.tariffCode(), "Tariff code is required");
            if (!tariffCode.equalsIgnoreCase(tariff.getTariffCode())) {
                tariffRepository.findByTariffCodeIgnoreCase(tariffCode)
                        .filter(existing -> !existing.getId().equals(id))
                        .ifPresent(existing -> {
                            throw new InvalidRequestException(
                                    "A tariff with code " + tariffCode + " already exists");
                        });
            }
            tariff.setTariffCode(tariffCode);
        }
        if (command.tariffName() != null) {
            tariff.setTariffName(requireText(command.tariffName(), "Tariff name is required"));
        }
        if (command.minAmount() != null) {
            validateAmount(command.minAmount());
            tariff.setMinAmount(command.minAmount());
        }
        if (command.maxPeriod() != null) {
            validatePeriod(command.maxPeriod());
            tariff.setMaxPeriod(command.maxPeriod());
        }
        return tariffRepository.save(tariff);
    }

    @Override
    public void deleteTariff(Long id) {
        tariffRepository.delete(requireTariff(id));
    }

    @Override
    public PaymentPlanConfig getConfig() {
        return configRepository.findFirstByOrderByIdAsc().orElseGet(() -> {
            PaymentPlanConfig config = new PaymentPlanConfig();
            config.setNumberOfPlans(DEFAULT_NUMBER_OF_PLANS);
            config.setFirstNoticeDays(DEFAULT_FIRST_NOTICE_DAYS);
            config.setSecondNoticeDays(DEFAULT_SECOND_NOTICE_DAYS);
            config.setSummonDays(DEFAULT_SUMMON_DAYS);
            config.setActive(true);
            config.setDeleted(false);
            return configRepository.save(config);
        });
    }

    @Override
    public PaymentPlanConfig updateConfig(UpdateConfigCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Payment plan config payload is required");
        }
        PaymentPlanConfig config = getConfig();
        if (command.numberOfPlans() != null) {
            if (command.numberOfPlans() <= 0) {
                throw new InvalidRequestException("Number of plans must be greater than zero");
            }
            config.setNumberOfPlans(command.numberOfPlans());
        }
        if (command.firstNoticeDays() != null) {
            config.setFirstNoticeDays(validateDays(command.firstNoticeDays(), "First notice days"));
        }
        if (command.secondNoticeDays() != null) {
            config.setSecondNoticeDays(validateDays(command.secondNoticeDays(), "Second notice days"));
        }
        if (command.summonDays() != null) {
            config.setSummonDays(validateDays(command.summonDays(), "Summon days"));
        }
        return configRepository.save(config);
    }

    @Override
    public PaymentPlanMessageTemplate getMessageTemplate() {
        return templateRepository.findFirstByOrderByIdAsc().orElseGet(() -> {
            PaymentPlanMessageTemplate template = new PaymentPlanMessageTemplate();
            template.setTemplate("");
            template.setActive(true);
            template.setDeleted(false);
            return templateRepository.save(template);
        });
    }

    @Override
    public PaymentPlanMessageTemplate updateMessageTemplate(UpdateMessageTemplateCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Message template payload is required");
        }
        String templateText = command.template() == null ? "" : command.template();
        if (templateText.length() > 2000) {
            throw new InvalidRequestException("Template must not exceed 2000 characters");
        }
        PaymentPlanMessageTemplate template = getMessageTemplate();
        template.setTemplate(templateText);
        return templateRepository.save(template);
    }

    private PaymentPlanTariff requireTariff(Long id) {
        if (id == null) {
            throw new InvalidRequestException("Tariff id is required");
        }
        PaymentPlanTariff tariff = tariffRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Payment plan tariff not found: " + id));
        if (tariff.isDeleted()) {
            throw new RecordNotFoundException("Payment plan tariff not found: " + id);
        }
        return tariff;
    }

    private void validateAmount(BigDecimal amount) {
        if (amount != null && amount.signum() < 0) {
            throw new InvalidRequestException("Minimum amount must not be negative");
        }
    }

    private void validatePeriod(Integer period) {
        if (period != null && period <= 0) {
            throw new InvalidRequestException("Maximum period must be greater than zero");
        }
    }

    private int validateDays(Integer days, String label) {
        if (days < 0) {
            throw new InvalidRequestException(label + " must not be negative");
        }
        return days;
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new InvalidRequestException(message);
        }
        return value.trim();
    }
}
