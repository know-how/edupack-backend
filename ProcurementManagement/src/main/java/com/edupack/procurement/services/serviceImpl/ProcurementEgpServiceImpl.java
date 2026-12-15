package com.edupack.procurement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.procurement.Model.ProcurementEgpSetting;
import com.edupack.procurement.Model.ProcurementEgpSubmission;
import com.edupack.procurement.Model.ProcurementRequisitionLine;
import com.edupack.procurement.Model.ProcurementRfqHeader;
import com.edupack.procurement.Model.ProcurementRfqLine;
import com.edupack.procurement.Repositories.ProcurementEgpSettingRepository;
import com.edupack.procurement.Repositories.ProcurementEgpSubmissionRepository;
import com.edupack.procurement.Repositories.ProcurementRfqHeaderRepository;
import com.edupack.procurement.Repositories.ProcurementRfqLineRepository;
import com.edupack.procurement.services.ProcurementEgpService;
import com.edupack.procurement.services.commands.EgpSettingsCommand;
import com.edupack.procurement.services.dto.EgpSettingsView;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
public class ProcurementEgpServiceImpl implements ProcurementEgpService {

    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_REJECTED = "REJECTED";
    private static final String EGP_NOT_PUSHED = "NOT_PUSHED";
    private static final String EGP_SUBMITTED = "SUBMITTED";
    private static final String EGP_PUBLISHED = "PUBLISHED";
    private static final String EGP_FAILED = "FAILED";
    private static final String API_KEY_MASK = "********";

    private final ProcurementEgpSettingRepository settingRepository;
    private final ProcurementEgpSubmissionRepository submissionRepository;
    private final ProcurementRfqHeaderRepository rfqHeaderRepository;
    private final ProcurementRfqLineRepository rfqLineRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(readOnly = true)
    public EgpSettingsView getSettings() {
        return toView(loadSettings());
    }

    @Override
    public EgpSettingsView updateSettings(EgpSettingsCommand command) {
        if (command == null) {
            throw new InvalidRequestException("eGP settings payload is required");
        }
        ProcurementEgpSetting setting = loadSettings();
        if (command.enabled() != null) setting.setEnabled(command.enabled());
        if (command.simulationMode() != null) setting.setSimulationMode(command.simulationMode());
        if (command.environment() != null) {
            setting.setEnvironment(command.environment().trim().toUpperCase(Locale.ROOT));
        }
        if (command.baseUrl() != null) setting.setBaseUrl(trimToNull(command.baseUrl()));
        if (command.apiKey() != null && !command.apiKey().equals(API_KEY_MASK)) {
            setting.setApiKey(trimToNull(command.apiKey()));
        }
        if (command.entityCode() != null) setting.setEntityCode(trimToNull(command.entityCode()));
        if (command.entityName() != null) setting.setEntityName(trimToNull(command.entityName()));
        if (command.publishPath() != null) {
            String path = trimToNull(command.publishPath());
            setting.setPublishPath(path == null ? "/tenders/publish" : path);
        }
        if (command.defaultCurrency() != null) {
            setting.setDefaultCurrency(trimToNull(command.defaultCurrency()));
        }
        if (command.defaultCategory() != null) {
            setting.setDefaultCategory(trimToNull(command.defaultCategory()));
        }
        if (command.timeoutSeconds() != null) {
            if (command.timeoutSeconds() < 1 || command.timeoutSeconds() > 300) {
                throw new InvalidRequestException("Timeout must be between 1 and 300 seconds");
            }
            setting.setTimeoutSeconds(command.timeoutSeconds());
        }
        if (setting.isEnabled() && !setting.isSimulationMode()) {
            if (!StringUtils.hasText(setting.getBaseUrl())) {
                throw new InvalidRequestException("eGP base URL is required for live submissions");
            }
            if (!setting.getBaseUrl().startsWith("http://") && !setting.getBaseUrl().startsWith("https://")) {
                throw new InvalidRequestException("eGP base URL must start with http:// or https://");
            }
            if (!StringUtils.hasText(setting.getEntityCode())) {
                throw new InvalidRequestException("Procuring entity code is required for live eGP submissions");
            }
        }
        if (!StringUtils.hasText(setting.getPublishPath())) {
            setting.setPublishPath("/tenders/publish");
        }
        setting.setActive(true);
        setting.setDeleted(false);
        return toView(settingRepository.save(setting));
    }

    @Override
    public ProcurementRfqHeader pushToEgp(Long rfqId) {
        ProcurementRfqHeader rfq = rfqHeaderRepository.findById(rfqId)
                .filter(found -> !found.isDeleted())
                .orElseThrow(() -> new RecordNotFoundException("RFQ not found with id: " + rfqId));
        String status = rfq.getStatus() == null ? "" : rfq.getStatus().toUpperCase(Locale.ROOT);
        if (STATUS_PENDING.equals(status) || STATUS_REJECTED.equals(status)) {
            throw new InvalidRequestException("RFQ " + rfq.getRfqNumber()
                    + " must complete approval stages before it can be pushed to eGP");
        }
        String egpStatus = rfq.getEgpStatus() == null ? EGP_NOT_PUSHED : rfq.getEgpStatus().toUpperCase(Locale.ROOT);
        if (EGP_SUBMITTED.equals(egpStatus) || EGP_PUBLISHED.equals(egpStatus)) {
            throw new InvalidRequestException("RFQ " + rfq.getRfqNumber()
                    + " has already been pushed to eGP (reference " + rfq.getEgpReference() + ")");
        }
        ProcurementEgpSetting setting = loadSettings();
        if (!setting.isEnabled()) {
            throw new InvalidRequestException("eGP integration is disabled. Enable it in eGP Settings.");
        }

        String payloadJson;
        try {
            payloadJson = objectMapper.writeValueAsString(buildPayload(rfq, setting));
        } catch (Exception ex) {
            throw new InvalidRequestException("Could not build eGP payload: " + ex.getMessage());
        }

        String reference;
        String responseBody;
        String message;
        String finalStatus;
        Integer httpStatus = null;

        if (setting.isSimulationMode()) {
            reference = "EGP-ZW-" + Year.now().getValue() + "-" + String.format("%05d", rfq.getId());
            responseBody = "{\"reference\":\"" + reference
                    + "\",\"status\":\"ACCEPTED\",\"message\":\"Simulated eGP Zimbabwe submission accepted\"}";
            message = "Simulated eGP Zimbabwe submission accepted";
            finalStatus = EGP_SUBMITTED;
            httpStatus = 202;
        } else {
            try {
                String baseUrl = setting.getBaseUrl().endsWith("/")
                        ? setting.getBaseUrl().substring(0, setting.getBaseUrl().length() - 1)
                        : setting.getBaseUrl();
                int timeoutMs = (setting.getTimeoutSeconds() == null ? 30 : setting.getTimeoutSeconds()) * 1000;
                SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
                factory.setConnectTimeout(timeoutMs);
                factory.setReadTimeout(timeoutMs);
                RestClient client = RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
                var request = client.post()
                        .uri(setting.getPublishPath())
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-Procuring-Entity", setting.getEntityCode() == null ? "" : setting.getEntityCode())
                        .body(payloadJson);
                if (StringUtils.hasText(setting.getApiKey())) {
                    request = request.header("Authorization", "Bearer " + setting.getApiKey().trim())
                            .header("X-API-Key", setting.getApiKey().trim());
                }
                ResponseEntity<String> response = request.retrieve().toEntity(String.class);
                httpStatus = response.getStatusCode().value();
                responseBody = response.getBody() == null ? "" : response.getBody();
                ParsedResponse parsed = parseResponse(responseBody);
                reference = parsed.reference() != null ? parsed.reference() : rfq.getRfqNumber();
                message = parsed.message() != null ? parsed.message() : "Submitted to eGP";
                finalStatus = parsed.published() ? EGP_PUBLISHED : EGP_SUBMITTED;
            } catch (RestClientResponseException ex) {
                httpStatus = ex.getStatusCode().value();
                responseBody = ex.getResponseBodyAsString();
                return recordFailure(rfq, payloadJson, responseBody,
                        "eGP rejected the submission (" + httpStatus + "): " + ex.getStatusText(), httpStatus);
            } catch (ResourceAccessException ex) {
                return recordFailure(rfq, payloadJson, null,
                        "Could not reach eGP: " + ex.getMessage(), null);
            } catch (Exception ex) {
                return recordFailure(rfq, payloadJson, null,
                        "eGP submission failed: " + ex.getMessage(), null);
            }
        }

        rfq.setEgpStatus(finalStatus);
        rfq.setEgpReference(reference);
        rfq.setEgpPushedDate(LocalDate.now());
        rfq.setEgpResponseMessage(truncate(message, 1000));
        rfq = rfqHeaderRepository.save(rfq);

        ProcurementEgpSubmission submission = new ProcurementEgpSubmission();
        submission.setRfq(rfq);
        submission.setStatus(finalStatus);
        submission.setReference(reference);
        submission.setRequestPayload(payloadJson);
        submission.setResponseBody(responseBody);
        submission.setHttpStatus(httpStatus);
        submission.setAttemptedBy(actor());
        submission.setAttemptedDate(LocalDateTime.now());
        submission.setActive(true);
        submission.setDeleted(false);
        submissionRepository.save(submission);
        return rfq;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProcurementEgpSubmission> submissions(Long rfqId) {
        if (rfqHeaderRepository.findById(rfqId).filter(found -> !found.isDeleted()).isEmpty()) {
            throw new RecordNotFoundException("RFQ not found with id: " + rfqId);
        }
        return submissionRepository.findByRfqIdOrderByIdDesc(rfqId);
    }

    private ProcurementRfqHeader recordFailure(ProcurementRfqHeader rfq, String payloadJson,
                                               String responseBody, String errorMessage, Integer httpStatus) {
        rfq.setEgpStatus(EGP_FAILED);
        rfq.setEgpResponseMessage(truncate(errorMessage, 1000));
        rfq = rfqHeaderRepository.save(rfq);

        ProcurementEgpSubmission submission = new ProcurementEgpSubmission();
        submission.setRfq(rfq);
        submission.setStatus(EGP_FAILED);
        submission.setReference(rfq.getEgpReference());
        submission.setRequestPayload(payloadJson);
        submission.setResponseBody(responseBody);
        submission.setErrorMessage(truncate(errorMessage, 1000));
        submission.setHttpStatus(httpStatus);
        submission.setAttemptedBy(actor());
        submission.setAttemptedDate(LocalDateTime.now());
        submission.setActive(true);
        submission.setDeleted(false);
        submissionRepository.save(submission);
        return rfq;
    }

    private Map<String, Object> buildPayload(ProcurementRfqHeader rfq, ProcurementEgpSetting setting) {
        Map<String, Object> payload = new LinkedHashMap<>();
        String title = StringUtils.hasText(rfq.getCategory())
                ? rfq.getCategory() + " - " + rfq.getRfqNumber()
                : "Request for Quotation " + rfq.getRfqNumber();
        payload.put("reference", rfq.getRfqNumber());
        payload.put("noticeType", "REQUEST_FOR_QUOTATION");
        payload.put("title", title);
        payload.put("description", rfq.getDescription());
        payload.put("category", StringUtils.hasText(rfq.getCategory()) ? rfq.getCategory() : setting.getDefaultCategory());
        payload.put("procuringEntityCode", setting.getEntityCode());
        payload.put("procuringEntityName", setting.getEntityName());
        payload.put("publishedDate", LocalDate.now().toString());
        payload.put("startDate", rfq.getStartDate() == null ? null : rfq.getStartDate().toString());
        payload.put("closingDate", rfq.getEndDate() == null ? null : rfq.getEndDate().toString());
        payload.put("currency", setting.getDefaultCurrency() == null ? "USD" : setting.getDefaultCurrency());

        List<Map<String, Object>> lines = new ArrayList<>();
        int lineNumber = 1;
        for (ProcurementRfqLine rfqLine : rfqLineRepository.findByHeaderIdOrderByIdAsc(rfq.getId())) {
            ProcurementRequisitionLine requisitionLine = rfqLine.getRequisitionLine();
            Map<String, Object> line = new LinkedHashMap<>();
            line.put("lineNumber", lineNumber++);
            line.put("description", requisitionLine == null ? "RFQ line " + rfqLine.getId()
                    : requisitionLine.getItemSpecification());
            line.put("quantity", rfqLine.getQuantity());
            String unit = null;
            if (requisitionLine != null) {
                if (requisitionLine.getUnitOfMeasure() != null) {
                    unit = requisitionLine.getUnitOfMeasure().getCode() != null
                            ? requisitionLine.getUnitOfMeasure().getCode()
                            : requisitionLine.getUnitOfMeasure().getName();
                } else if (requisitionLine.getItemUnit() != null) {
                    unit = requisitionLine.getItemUnit().getUnit();
                }
            }
            line.put("unitOfMeasure", unit);
            line.put("estimatedUnitCost", rfqLine.getUnitCost());
            line.put("estimatedTotalCost", rfqLine.getTotalCost());
            lines.add(line);
        }
        payload.put("lines", lines);
        return payload;
    }

    private ParsedResponse parseResponse(String body) {
        if (!StringUtils.hasText(body)) {
            return new ParsedResponse(null, null, false);
        }
        try {
            Map<String, Object> map = objectMapper.readValue(body, new TypeReference<>() {});
            String reference = firstText(map, "reference", "referenceNumber", "tenderId", "noticeNumber", "id");
            String message = firstText(map, "message", "status", "description", "detail");
            String status = map.get("status") == null ? "" : String.valueOf(map.get("status"));
            boolean published = status.toUpperCase(Locale.ROOT).contains("PUBLISH");
            return new ParsedResponse(reference, message, published);
        } catch (Exception ex) {
            return new ParsedResponse(null, null, false);
        }
    }

    private String firstText(Map<String, Object> map, String... keys) {
        for (String key : keys) {
            Object value = map.get(key);
            if (value != null && StringUtils.hasText(String.valueOf(value))) {
                return String.valueOf(value);
            }
        }
        return null;
    }

    private ProcurementEgpSetting loadSettings() {
        ProcurementEgpSetting setting = settingRepository.findFirstByDeletedFalseOrderByIdAsc().orElse(null);
        if (setting != null) {
            return setting;
        }
        ProcurementEgpSetting created = new ProcurementEgpSetting();
        created.setActive(true);
        created.setDeleted(false);
        return settingRepository.save(created);
    }

    private EgpSettingsView toView(ProcurementEgpSetting setting) {
        boolean configured = StringUtils.hasText(setting.getApiKey());
        return new EgpSettingsView(
                setting.getId(),
                setting.isEnabled(),
                setting.isSimulationMode(),
                setting.getEnvironment(),
                setting.getBaseUrl(),
                configured ? API_KEY_MASK : "",
                configured,
                setting.getEntityCode(),
                setting.getEntityName(),
                setting.getPublishPath(),
                setting.getDefaultCurrency(),
                setting.getDefaultCategory(),
                setting.getTimeoutSeconds());
    }

    private String actor() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication == null || authentication.getName() == null
                ? "system" : authentication.getName();
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String truncate(String value, int max) {
        if (value == null) {
            return null;
        }
        return value.length() <= max ? value : value.substring(0, max);
    }

    private record ParsedResponse(String reference, String message, boolean published) {
    }
}
