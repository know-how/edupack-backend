package com.edupack.financialcore.api;

import com.edupack.commons.lookup.LookupItem;
import com.edupack.commons.lookup.LookupPage;
import com.edupack.commons.lookup.LookupSupport;
import com.edupack.financialcore.Model.ChartOfAccount;
import com.edupack.financialcore.Model.CostCenter;
import com.edupack.financialcore.Repositories.ChartOfAccountRepository;
import com.edupack.financialcore.Repositories.CostCenterRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@Tag(name = "Finance Lookups")
@RequestMapping("/v1/finance/lookup")
@RequiredArgsConstructor
public class FinanceLookupController {
    private final ChartOfAccountRepository chartOfAccountRepository;
    private final CostCenterRepository costCenterRepository;

    @GetMapping("/chart-of-accounts")
    @Transactional(readOnly = true)
    @Operation(summary = "Searchable lookup for chart of accounts")
    public LookupPage chartOfAccounts(@RequestParam(required = false) String search,
                                      @RequestParam(defaultValue = "0") int page,
                                      @RequestParam(defaultValue = "20") int size,
                                      @RequestParam(required = false) String accountType) {
        List<LookupItem> items = chartOfAccountRepository.findByDeletedFalseOrderByAccountNumberAsc().stream()
                .filter(a -> accountType == null || accountType.isBlank()
                        || (a.getAccountType() != null && a.getAccountType().equalsIgnoreCase(accountType)))
                .map(a -> {
                    Map<String, Object> meta = new LinkedHashMap<>();
                    meta.put("accountNumber", a.getAccountNumber());
                    meta.put("accountName", a.getAccountName());
                    meta.put("accountType", a.getAccountType());
                    meta.put("normalBalance", a.getNormalBalance());
                    meta.put("status", a.getStatus());
                    return new LookupItem(a.getId(), a.getAccountNumber() + " - " + a.getAccountName(),
                            a.getAccountNumber(), meta);
                }).toList();
        return LookupSupport.page(items, search, page, size);
    }

    @GetMapping("/cost-centers")
    @Transactional(readOnly = true)
    @Operation(summary = "Searchable lookup for cost centres")
    public LookupPage costCenters(@RequestParam(required = false) String search,
                                  @RequestParam(defaultValue = "0") int page,
                                  @RequestParam(defaultValue = "20") int size) {
        List<LookupItem> items = costCenterRepository.findByDeletedFalseOrderByCodeAsc().stream()
                .map(c -> {
                    Map<String, Object> meta = new LinkedHashMap<>();
                    meta.put("name", c.getName());
                    meta.put("description", c.getDescription());
                    meta.put("moduleRoute", c.getModuleRoute());
                    return new LookupItem(c.getId(), c.getCode() + " - " + c.getName(), c.getCode(), meta);
                }).toList();
        return LookupSupport.page(items, search, page, size);
    }
}
