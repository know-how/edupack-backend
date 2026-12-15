package com.edupack.procurement.services.serviceImpl;

import com.edupack.financialcore.Repositories.FinanceBudgetRepository;
import com.edupack.procurement.Repositories.ProcurementOrderHeaderRepository;
import com.edupack.procurement.Repositories.ProcurementRequisitionHeaderRepository;
import com.edupack.procurement.Repositories.ProcurementSupplierRepository;
import com.edupack.procurement.services.ProcurementDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProcurementDashboardServiceImpl implements ProcurementDashboardService {

    private final ProcurementRequisitionHeaderRepository requisitionHeaderRepository;
    private final ProcurementOrderHeaderRepository orderHeaderRepository;
    private final ProcurementSupplierRepository supplierRepository;
    private final FinanceBudgetRepository financeBudgetRepository;

    @Override
    public DashboardSummary summary() {
        BigDecimal procurementBudgetAvailable = financeBudgetRepository
                .findByDeletedFalseOrderByCreatedDateDesc()
                .stream()
                .filter(budget -> {
                    String type = budget.getBudgetType() == null ? "GENERAL" : budget.getBudgetType();
                    return "PROCUREMENT".equalsIgnoreCase(type) || "GENERAL".equalsIgnoreCase(type);
                })
                .map(budget -> nonNull(budget.getBudgetAmount()).subtract(nonNull(budget.getConsumedAmount())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new DashboardSummary(
                statusCounts(requisitionHeaderRepository.countGroupedByStatus()),
                statusCounts(orderHeaderRepository.countGroupedByStatus()),
                supplierRepository.countByDeletedFalse(),
                procurementBudgetAvailable);
    }

    private Map<String, Long> statusCounts(List<Object[]> rows) {
        Map<String, Long> counts = new LinkedHashMap<>();
        if (rows == null) {
            return counts;
        }
        for (Object[] row : rows) {
            String status = row[0] == null ? "UNKNOWN" : String.valueOf(row[0]);
            long count = row[1] instanceof Number number ? number.longValue() : 0L;
            counts.put(status, count);
        }
        return counts;
    }

    private BigDecimal nonNull(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
