package com.edupack.utilities.ai.tools;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Configuration for the read-only AI tool surface.
 *
 * <p>Only entities explicitly listed in {@link #entities} (logical name to JPA
 * entity simple class name) can ever be queried. This is a deliberate
 * allow-list: the model is untrusted input, so it can only name an entity that
 * an administrator has previously exposed. Set {@code allow-all-entities} only
 * in development.
 */
@Component
@ConfigurationProperties(prefix = "ai.tools")
@Getter
@Setter
public class AiToolProperties {

    /** Master switch for the read-only tool endpoints. */
    private boolean enabled = true;

    /** Rows returned when a caller does not specify a limit. */
    private int defaultRows = 25;

    /** Hard cap on rows returned by any query, regardless of request. */
    private int maxRows = 100;

    /**
     * Development escape hatch: expose every JPA entity discovered at startup.
     * Access is still permission-checked per module, but keep this false in
     * production so only curated entities are reachable.
     */
    private boolean allowAllEntities = false;

    /**
     * Field-name fragments that are never returned, even when the caller has
     * permission on the owning entity. Guards credentials and secrets that may
     * live on otherwise-readable tables.
     */
    private Set<String> sensitiveFieldTokens = Set.of(
            "password", "passwd", "passwordhash", "refreshtoken", "accesstoken",
            "apikey", "secret", "pin", "otp", "cvv", "token"
    );

    /**
     * Logical entity name (what the model may ask for) mapped to the JPA entity
     * simple class name. Extend this map (or override in application.yml) to
     * expose more domains.
     */
    private Map<String, String> entities = defaults();

    private static Map<String, String> defaults() {
        Map<String, String> map = new LinkedHashMap<>();
        // Human resources
        map.put("employees", "HumanResourceEmployee");
        map.put("departments", "HumanResourceDepartment");
        map.put("subDepartments", "HumanResourceSubDepartment");
        map.put("sections", "HumanResourceSection");
        map.put("designations", "HumanResourceDesignation");
        // Parameters / reference data
        map.put("campuses", "Campus");
        map.put("institutes", "Institute");
        map.put("countries", "Country");
        map.put("currencies", "SystemCurrency");
        map.put("banks", "Bank");
        map.put("holidays", "Holiday");
        map.put("holidayDefinitions", "HolidayDefinition");
        map.put("schoolAccounts", "SchoolAccount");
        // Financial core
        map.put("budgets", "FinanceBudget");
        map.put("budgetAllocations", "FinanceBudgetAllocation");
        map.put("chartOfAccounts", "ChartOfAccount");
        map.put("costCenters", "CostCenter");
        map.put("fiscalYears", "FiscalYear");
        map.put("journalEntries", "JournalEntry");
        map.put("journalEntryLines", "JournalEntryLine");
        map.put("ledgerAccounts", "LedgerAccount");
        // Billing
        map.put("invoices", "Invoice");
        map.put("invoiceLines", "InvoiceLine");
        map.put("studentAccounts", "StudentAccount");
        map.put("paymentAllocations", "PaymentAllocation");
        map.put("creditNotes", "CreditNote");
        map.put("debitNotes", "DebitNote");
        map.put("billingRuns", "BillingRun");
        // Student portal
        map.put("studentProgressions", "StudentProgression");
        return map;
    }
}
