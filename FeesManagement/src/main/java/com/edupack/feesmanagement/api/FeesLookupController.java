package com.edupack.feesmanagement.api;

import com.edupack.commons.lookup.LookupItem;
import com.edupack.commons.lookup.LookupPage;
import com.edupack.commons.lookup.LookupSupport;
import com.edupack.feesmanagement.Models.Discount;
import com.edupack.feesmanagement.Models.Enums.FeeStructureStatus;
import com.edupack.feesmanagement.Models.FeeItem;
import com.edupack.feesmanagement.Models.FeeStructure;
import com.edupack.feesmanagement.Repositories.DiscountRepository;
import com.edupack.feesmanagement.Repositories.FeeItemRepository;
import com.edupack.feesmanagement.Repositories.FeeStructureRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@RestController
@Tag(name = "Fees Management Lookups")
@RequestMapping("/v1/fees-management")
@RequiredArgsConstructor
public class FeesLookupController {
    private final FeeItemRepository feeItemRepository;
    private final FeeStructureRepository feeStructureRepository;
    private final DiscountRepository discountRepository;

    @GetMapping("/fee-items/lookup")
    @Transactional(readOnly = true)
    @Operation(summary = "Searchable lookup for fee items")
    public LookupPage feeItems(@RequestParam(required = false) String search,
                               @RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "20") int size,
                               @RequestParam(required = false) String category,
                               @RequestParam(required = false) Boolean active) {
        List<LookupItem> items = feeItemRepository.findByDeletedFalseOrderByFeeCodeAsc().stream()
                .filter(FeeItem::isActive)
                .filter(item -> active == null || active.equals(item.isActive()))
                .filter(item -> category == null || category.isBlank()
                        || (item.getCategory() != null && item.getCategory().name().equalsIgnoreCase(category)))
                .map(item -> {
                    Map<String, Object> meta = new LinkedHashMap<>();
                    meta.put("feeCode", item.getFeeCode());
                    meta.put("category", item.getCategory() == null ? null : item.getCategory().name());
                    meta.put("refundable", item.getRefundable());
                    meta.put("glAccount", item.glAccountSummary());
                    String label = item.getName() + " (" + item.getFeeCode() + ")";
                    return new LookupItem(item.getId(), label, item.getFeeCode(), meta);
                }).toList();
        return LookupSupport.page(items, search, page, size);
    }

    @GetMapping("/fee-structures/lookup")
    @Transactional(readOnly = true)
    @Operation(summary = "Searchable, dependent lookup for fee structures")
    public LookupPage feeStructures(@RequestParam(required = false) String search,
                                    @RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "20") int size,
                                    @RequestParam(required = false) Long programId,
                                    @RequestParam(required = false) Long academicYearId,
                                    @RequestParam(required = false) String status,
                                    @RequestParam(required = false) Long currencyId) {
        List<LookupItem> items = new ArrayList<>();
        for (FeeStructure s : feeStructureRepository.findByDeletedFalseOrderByCreatedDateDesc()) {
            if (programId != null && (s.getProgram() == null || !programId.equals(s.getProgram().getId()))) continue;
            if (academicYearId != null && (s.getAdmissionAcademicYear() == null
                    || !academicYearId.equals(s.getAdmissionAcademicYear().getId()))) continue;
            if (status != null && !status.isBlank() && (s.getStatus() == null
                    || !s.getStatus().name().equalsIgnoreCase(status))) continue;
            if (currencyId != null && (s.getCurrency() == null || !currencyId.equals(s.getCurrency().getId()))) continue;
            Map<String, Object> meta = new LinkedHashMap<>();
            meta.put("programId", s.getProgram() == null ? null : s.getProgram().getId());
            meta.put("programName", s.getProgram() == null ? null : s.getProgram().getName());
            meta.put("academicYearId", s.getAdmissionAcademicYear() == null ? null : s.getAdmissionAcademicYear().getId());
            meta.put("academicYearName", s.academicYearSummary() == null ? null : s.academicYearSummary().get("name"));
            meta.put("yearOfStudy", s.getYearOfStudy());
            meta.put("studentCategory", s.getStudentCategory() == null ? null : s.getStudentCategory().name());
            meta.put("currency", s.currencySummary());
            meta.put("status", s.getStatus() == null ? null : s.getStatus().name());
            meta.put("version", s.getStructureVersion());
            meta.put("effectiveFrom", s.getEffectiveFrom());
            meta.put("effectiveTo", s.getEffectiveTo());
            String code = (s.getProgram() == null ? "" : s.getProgram().getCode())
                    + "-" + (s.academicYearSummary() == null ? "" : s.academicYearSummary().get("name"))
                    + "-Y" + s.getYearOfStudy() + "-V" + s.getStructureVersion();
            items.add(new LookupItem(s.getId(), s.getName(), code, meta));
        }
        return LookupSupport.page(items, search, page, size);
    }

    @GetMapping("/discounts/lookup")
    @Transactional(readOnly = true)
    @Operation(summary = "Searchable lookup for discounts")
    public LookupPage discounts(@RequestParam(required = false) String search,
                                @RequestParam(defaultValue = "0") int page,
                                @RequestParam(defaultValue = "20") int size,
                                @RequestParam(required = false) Boolean active) {
        List<LookupItem> items = discountRepository.findByDeletedFalseOrderByCodeAsc().stream()
                .filter(d -> active == null || active.equals(d.isActive()))
                .map(d -> {
                    Map<String, Object> meta = new LinkedHashMap<>();
                    meta.put("name", d.getName());
                    meta.put("type", d.getDiscountType() == null ? null : d.getDiscountType().name());
                    meta.put("value", d.getValue());
                    meta.put("validFrom", d.getValidFrom());
                    meta.put("validTo", d.getValidTo());
                    meta.put("requiresApproval", d.getRequiresApproval());
                    meta.put("active", d.isActive());
                    meta.put("feeItems", d.feeItemsSummary());
                    return new LookupItem(d.getId(), d.getName() + " (" + d.getCode() + ")", d.getCode(), meta);
                }).toList();
        return LookupSupport.page(items, search, page, size);
    }
}
