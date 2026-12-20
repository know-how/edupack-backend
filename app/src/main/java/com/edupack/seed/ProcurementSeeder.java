package com.edupack.seed;

import com.edupack.financialcore.Model.FinanceBudget;
import com.edupack.financialcore.Model.FiscalYear;
import com.edupack.financialcore.Model.VoteLine;
import com.edupack.financialcore.Repositories.CostCenterRepository;
import com.edupack.financialcore.Repositories.FinanceBudgetRepository;
import com.edupack.financialcore.Repositories.FiscalYearRepository;
import com.edupack.financialcore.Repositories.VoteLineRepository;
import com.edupack.procurement.Model.ProcurementComparativeSchedule;
import com.edupack.procurement.Model.ProcurementOrderHeader;
import com.edupack.procurement.Model.ProcurementRequisitionHeader;
import com.edupack.procurement.Model.ProcurementRequisitionLine;
import com.edupack.procurement.Model.ProcurementRequisitionStage;
import com.edupack.procurement.Model.ProcurementRfqHeader;
import com.edupack.procurement.Model.ProcurementRfqLine;
import com.edupack.procurement.Model.ProcurementSupplier;
import com.edupack.procurement.Repositories.ProcurementRequisitionStageRepository;
import com.edupack.procurement.Repositories.ProcurementRfqLineRepository;
import com.edupack.procurement.Repositories.ProcurementSupplierRepository;
import com.edupack.procurement.services.ComparativeService;
import com.edupack.procurement.services.OrderService;
import com.edupack.procurement.services.RequisitionService;
import com.edupack.procurement.services.RfqService;
import com.edupack.procurement.services.commands.CreateComparativeCommand;
import com.edupack.procurement.services.commands.CreateRequisitionCommand;
import com.edupack.procurement.services.commands.CreateRequisitionLineCommand;
import com.edupack.procurement.services.commands.CreateRfqCommand;
import com.edupack.procurement.services.commands.CreateRfqResponseCommand;
import com.edupack.procurement.services.commands.DecisionCommand;
import com.edupack.procurement.services.commands.RequisitionDecisionCommand;
import com.edupack.vouchermanagement.Model.Voucher;
import com.edupack.vouchermanagement.Model.VoucherStage;
import com.edupack.vouchermanagement.Repositories.VoucherStageRepository;
import com.edupack.vouchermanagement.services.VoucherService;
import com.edupack.vouchermanagement.services.commands.CreateOrderVoucherCommand;
import com.edupack.vouchermanagement.services.commands.CreateVoucherCommand;
import com.edupack.vouchermanagement.services.commands.PayVoucherCommand;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProcurementSeeder {

    private final SeedHelpers helpers;
    private final FiscalYearRepository fiscalYearRepository;
    private final CostCenterRepository costCenterRepository;
    private final FinanceBudgetRepository financeBudgetRepository;
    private final VoteLineRepository voteLineRepository;
    private final ProcurementSupplierRepository supplierRepository;
    private final ProcurementRequisitionStageRepository requisitionStageRepository;
    private final ProcurementRfqLineRepository rfqLineRepository;
    private final RequisitionService requisitionService;
    private final RfqService rfqService;
    private final ComparativeService comparativeService;
    private final OrderService orderService;
    private final VoucherStageRepository voucherStageRepository;
    private final VoucherService voucherService;

    public void seed() {
        FiscalYear fiscalYear = fiscalYearRepository.findByStatusAndDeletedFalse("OPEN").stream().findFirst()
                .orElseThrow(() -> new IllegalStateException("No OPEN fiscal year for seeding"));
        List<com.edupack.financialcore.Model.CostCenter> ccs = costCenterRepository.findByDeletedFalseOrderByCodeAsc();
        if (ccs.isEmpty()) {
            throw new IllegalStateException("No cost centres available");
        }
        com.edupack.financialcore.Model.CostCenter cc1 = ccs.get(0);
        com.edupack.financialcore.Model.CostCenter cc2 = ccs.size() > 1 ? ccs.get(1) : cc1;
        Long finDeptId = helpers.findDepartment("FIN").getId();
        Long prcDeptId = helpers.findDepartment("PRC").getId();

        VoteLine voteLine1 = ensureVoteLine("VL-PROC-001", "Procurement of goods and equipment",
                cc1.getId(), fiscalYear.getId(), "5700", new BigDecimal("400000"), "OPERATING");
        VoteLine voteLine2 = ensureVoteLine("VL-PROC-002", "Procurement of ICT equipment",
                cc2.getId(), fiscalYear.getId(), "5700", new BigDecimal("300000"), "CAPITAL");
        VoteLine voteLine3 = ensureVoteLine("VL-OPEX-001", "Operational expenditure - utilities and services",
                cc1.getId(), fiscalYear.getId(), "5700", new BigDecimal("400000"), "OPERATING");

        FinanceBudget budget = financeBudgetRepository.findByDeletedFalseAndBudgetTypeOrderByCreatedDateDesc("PROCUREMENT").stream()
                .findFirst()
                .orElseGet(() -> {
                    FinanceBudget created = new FinanceBudget();
                    created.setFiscalYearId(fiscalYear.getId());
                    created.setCostCenterId(cc1.getId());
                    created.setDepartmentId(finDeptId);
                    created.setAccountNumber("5700");
                    created.setName("Procurement Goods Budget 2026");
                    created.setBudgetAmount(new BigDecimal("500000"));
                    created.setConsumedAmount(BigDecimal.ZERO);
                    created.setCurrency("USD");
                    created.setStatus("ACTIVE");
                    created.setBudgetType("PROCUREMENT");
                    return financeBudgetRepository.save(created);
                });

        List<ProcurementSupplier> suppliers = new ArrayList<>();
        suppliers.add(ensureSupplier("Office World Zimbabwe", "+263242700001", "sales@officeworld.local", "Harare"));
        suppliers.add(ensureSupplier("TechSupply Pvt Ltd", "+263242700002", "quotes@techsupply.local", "Harare"));
        suppliers.add(ensureSupplier("Lab Equipment Africa", "+263242700003", "info@labequip.local", "Bulawayo"));
        suppliers.add(ensureSupplier("Stationery Hub", "+263242700004", "orders@stationeryhub.local", "Harare"));

        if (requisitionStageRepository.findByDeletedFalseOrderByPriorityAscIdAsc().isEmpty()) {
            String[] names = {"HOD Review", "Finance Review", "Procurement Committee"};
            for (int i = 0; i < names.length; i++) {
                ProcurementRequisitionStage stage = new ProcurementRequisitionStage();
                stage.setName(names[i]);
                stage.setPriority(i + 1);
                requisitionStageRepository.save(stage);
            }
        }

        // 1. Pending at first stage
        requisitionService.create(new CreateRequisitionCommand(LocalDate.now().minusDays(8), prcDeptId,
                "Procurement Officer", "Office chairs for new staff",
                List.of(reqLine("Ergonomic office chairs", "10", "120", voteLine1)), budget.getId()));
        // 2. Approved stage 1 -> stage 2
        ProcurementRequisitionHeader req2 = requisitionService.create(new CreateRequisitionCommand(
                LocalDate.now().minusDays(7), prcDeptId, "Procurement Officer", "Laptops for finance department",
                List.of(reqLine("Core i7 laptop 16GB RAM", "4", "950", voteLine2)), budget.getId()));
        requisitionService.approve(req2.getId(), new RequisitionDecisionCommand("HOD Procurement", "Recommended for finance review"));
        // 3. Approved stage 2 -> stage 3 (pending committee)
        ProcurementRequisitionHeader req3 = requisitionService.create(new CreateRequisitionCommand(
                LocalDate.now().minusDays(6), prcDeptId, "Procurement Officer", "Laboratory microscopes",
                List.of(reqLine("Binocular laboratory microscope", "2", "650", voteLine1)), budget.getId()));
        requisitionService.approve(req3.getId(), new RequisitionDecisionCommand("HOD Procurement", "Recommended"));
        requisitionService.approve(req3.getId(), new RequisitionDecisionCommand("Finance Manager", "Budget confirmed"));
        // 4. Fully approved & allocated -> feeds RFQs/POs
        ProcurementRequisitionHeader req4 = requisitionService.create(new CreateRequisitionCommand(
                LocalDate.now().minusDays(10), prcDeptId, "Procurement Officer", "Equipment and network hardware",
                List.of(
                        reqLine("Diesel generator 15kVA", "1", "8000", voteLine1),
                        reqLine("24-port network switch", "2", "450", voteLine2),
                        reqLine("Office desks", "10", "120", voteLine1)), budget.getId()));
        requisitionService.approve(req4.getId(), new RequisitionDecisionCommand("HOD Procurement", "Recommended"));
        requisitionService.approve(req4.getId(), new RequisitionDecisionCommand("Finance Manager", "Budget confirmed"));
        requisitionService.approve(req4.getId(), new RequisitionDecisionCommand("Procurement Committee", "Approved for sourcing"));
        List<ProcurementRequisitionLine> req4Lines = requisitionService.findLines(req4.getId());
        for (ProcurementRequisitionLine line : req4Lines) {
            requisitionService.approveLine(line.getId(), new DecisionCommand("Procurement Committee", "Line approved for allocation"));
        }
        // 5. Rejected at finance review
        ProcurementRequisitionHeader req5 = requisitionService.create(new CreateRequisitionCommand(
                LocalDate.now().minusDays(5), prcDeptId, "Procurement Officer", "Cleaning consumables",
                List.of(reqLine("Industrial cleaning detergent 20L", "5", "60", voteLine3)), budget.getId()));
        requisitionService.approve(req5.getId(), new RequisitionDecisionCommand("HOD Procurement", "Recommended"));
        requisitionService.reject(req5.getId(), new RequisitionDecisionCommand("Finance Manager", "Not justified in current budget"));

        ProcurementRequisitionLine genLine = req4Lines.get(0);
        ProcurementRequisitionLine switchLine = req4Lines.get(1);
        ProcurementRequisitionLine deskLine = req4Lines.get(2);

        // RFQ 1 (generator): responses -> comparative -> award -> PO 1 (PENDING)
        ProcurementRfqHeader rfq1 = rfqService.create(new CreateRfqCommand(List.of(genLine.getId()),
                LocalDate.now().minusDays(3), LocalDate.now().plusDays(10), "Equipment",
                "Supply and delivery of diesel generator"));
        rfqService.addResponse(rfq1.getId(), new CreateRfqResponseCommand(suppliers.get(0).getId(),
                "/seed/quotes/officeworld-gen.pdf", LocalDate.now().minusDays(2), "Best value"));
        rfqService.addResponse(rfq1.getId(), new CreateRfqResponseCommand(suppliers.get(1).getId(),
                "/seed/quotes/techsupply-gen.pdf", LocalDate.now().minusDays(1), "Fast delivery"));
        List<ProcurementRfqLine> rfq1Lines = rfqLineRepository.findByHeaderIdOrderByIdAsc(rfq1.getId());
        ProcurementRfqLine rfqGenLine = rfq1Lines.get(0);
        ProcurementComparativeSchedule comp1 = comparativeService.recordComparative(rfqGenLine.getId(),
                new CreateComparativeCommand(suppliers.get(1).getId(), new BigDecimal("7800"), "VAT 15%", "30 days",
                        "60 days", "14 days", "YES", "NO", "YES", "YES"));
        comparativeService.recordComparative(rfqGenLine.getId(),
                new CreateComparativeCommand(suppliers.get(0).getId(), new BigDecimal("8200"), "VAT 15%", "30 days",
                        "60 days", "21 days", "YES", "NO", "YES", "YES"));
        comparativeService.recommend(comp1.getId());
        ProcurementOrderHeader po1 = comparativeService.award(comp1.getId());

        // RFQ 2 (network switches): award -> PO 2, then closed
        ProcurementRfqHeader rfq2 = rfqService.create(new CreateRfqCommand(List.of(switchLine.getId()),
                LocalDate.now().minusDays(2), LocalDate.now().plusDays(5), "ICT Equipment",
                "Supply of network switches"));
        rfqService.addResponse(rfq2.getId(), new CreateRfqResponseCommand(suppliers.get(1).getId(),
                "/seed/quotes/techsupply-switch.pdf", LocalDate.now().minusDays(1), "Compliant"));
        List<ProcurementRfqLine> rfq2Lines = rfqLineRepository.findByHeaderIdOrderByIdAsc(rfq2.getId());
        ProcurementComparativeSchedule comp3 = comparativeService.recordComparative(rfq2Lines.get(0).getId(),
                new CreateComparativeCommand(suppliers.get(1).getId(), new BigDecimal("890"), "VAT 15%", "30 days",
                        "60 days", "7 days", "YES", "NO", "YES", "YES"));
        comparativeService.recommend(comp3.getId());
        ProcurementOrderHeader po2 = comparativeService.award(comp3.getId());
        rfqService.close(rfq2.getId());

        // RFQ 3 (office desks): open with no responses
        rfqService.create(new CreateRfqCommand(List.of(deskLine.getId()), LocalDate.now(), LocalDate.now().plusDays(14),
                "Furniture", "Supply of office desks"));

        // PO2 submitted to voucher; PO1 stays PENDING
        orderService.submitToVoucher(po2.getId());

        seedVouchers(cc1.getId(), finDeptId, voteLine3.getVoteCode(), po1, po2);
        log.info("[demo-seed] Procurement: 5 requisitions, 3 RFQs, 2 purchase orders; vouchers seeded");
    }

    private CreateRequisitionLineCommand reqLine(String specification, String qty, String unitCost, VoteLine voteLine) {
        return new CreateRequisitionLineCommand(specification, new BigDecimal(qty), new BigDecimal(unitCost),
                null, null, voteLine.getVoteCode(), 1, "Seeded line", null, "INSTITUTIONAL", voteLine.getId());
    }

    private VoteLine ensureVoteLine(String code, String description, Long costCenterId, Long fiscalYearId,
                                    String accountNumber, BigDecimal budgetAmount, String category) {
        return voteLineRepository.findByVoteCodeIgnoreCaseAndDeletedFalse(code).orElseGet(() -> {
            VoteLine line = new VoteLine();
            line.setVoteCode(code);
            line.setDescription(description);
            line.setCostCenterId(costCenterId);
            line.setFiscalYearId(fiscalYearId);
            line.setAccountNumber(accountNumber);
            line.setProgramme("Operations");
            line.setCategory(category);
            line.setBudgetAmount(budgetAmount);
            line.setStatus("ACTIVE");
            line.setNotes("Seeded budget vote line");
            return voteLineRepository.save(line);
        });
    }

    private ProcurementSupplier ensureSupplier(String name, String phone, String email, String address) {
        return supplierRepository.findByNameIgnoreCaseAndDeletedFalse(name).orElseGet(() -> {
            ProcurementSupplier supplier = new ProcurementSupplier();
            supplier.setName(name);
            supplier.setPhoneNumber(phone);
            supplier.setEmail(email);
            supplier.setAddress(address);
            supplier.setStatus("ACTIVE");
            return supplierRepository.save(supplier);
        });
    }

    private void seedVouchers(Long departmentId, Long finDeptId, String voteCode, ProcurementOrderHeader po1,
                              ProcurementOrderHeader po2) {
        List<VoucherStage> stages = voucherStageRepository.findByDeletedFalseOrderByPriorityAsc();
        if (stages.isEmpty()) {
            String[] names = {"Initiator Review", "Finance Verification", "Director Approval", "Payment Authorisation"};
            for (int i = 0; i < names.length; i++) {
                VoucherStage stage = new VoucherStage();
                stage.setName(names[i]);
                stage.setPriority(i + 1);
                stage.setAllocation("Yes");
                voucherStageRepository.save(stage);
            }
        }

        // Stage 1 pending
        voucherService.createDirect(new CreateVoucherCommand(departmentId, LocalDate.now(),
                "Monthly electricity bill", "Finance Officer", "Operational", "Direct",
                "ZESA Holdings", "ZESA-001", voteCode, "NO", "1200/001", "NO",
                new BigDecimal("500"), null, null, LocalDate.now(), null));
        // Stage 2 pending (1 approval)
        Voucher v2 = voucherService.createDirect(new CreateVoucherCommand(departmentId, LocalDate.now(),
                "Water utilities settlement", "Finance Officer", "Operational", "Direct",
                "City Council Water", "WATER-001", voteCode, "NO", "1200/001", "NO",
                new BigDecimal("1200"), null, null, LocalDate.now(), null));
        voucherService.approve(v2.getId(), "Finance Manager", "Verified against meter reading");
        // Stage 3 pending (2 approvals)
        Voucher v3 = voucherService.createDirect(new CreateVoucherCommand(departmentId, LocalDate.now(),
                "Internet bandwidth renewal", "Finance Officer", "Operational", "Direct",
                "TelOne Zimbabwe", "TEL-001", voteCode, "NO", "1200/001", "NO",
                new BigDecimal("2500"), null, null, LocalDate.now(), null));
        voucherService.approve(v3.getId(), "Finance Manager", "Contract verified");
        voucherService.approve(v3.getId(), "Director Finance", "Approved for payment authorisation");
        // Stage 4 pending (3 approvals)
        Voucher v4 = voucherService.createDirect(new CreateVoucherCommand(departmentId, LocalDate.now(),
                "Security services monthly invoice", "Finance Officer", "Operational", "Direct",
                "SecureGuard Pvt Ltd", "SG-001", voteCode, "NO", "1200/001", "NO",
                new BigDecimal("800"), null, null, LocalDate.now(), null));
        voucherService.approve(v4.getId(), "Finance Manager", "Verified");
        voucherService.approve(v4.getId(), "Director Finance", "Approved");
        voucherService.approve(v4.getId(), "Chief Accountant", "Recommended for payment");
        // Order voucher from PO2 -> approved (4 approvals)
        Voucher v5 = voucherService.createFromOrder(new CreateOrderVoucherCommand(
                finDeptId, LocalDate.now(), "Order voucher for " + po2.getOrderNumber(),
                "Procurement Officer", "Order", po2.getSupplier().getName(), "SUP-001", voteCode, "NO",
                "1200/001", "NO", po2.getTotalAmount(), po2.getId(), null, null, LocalDate.now(), null));
        voucherService.approve(v5.getId(), "Procurement Manager", "Goods delivered as ordered");
        voucherService.approve(v5.getId(), "Finance Manager", "Verified PO and delivery");
        voucherService.approve(v5.getId(), "Director Finance", "Approved");
        voucherService.approve(v5.getId(), "Chief Accountant", "Final approval");
        // Order voucher from PO2 paid
        Voucher v6 = voucherService.createFromOrder(new CreateOrderVoucherCommand(
                finDeptId, LocalDate.now(), "Order voucher for " + po2.getOrderNumber(),
                "Procurement Officer", "Order", po2.getSupplier().getName(), "SUP-001", voteCode, "NO",
                "1200/001", "NO", po2.getTotalAmount(), po2.getId(), null, null, LocalDate.now(), null));
        voucherService.approve(v6.getId(), "Procurement Manager", "Goods delivered");
        voucherService.approve(v6.getId(), "Finance Manager", "Verified");
        voucherService.approve(v6.getId(), "Director Finance", "Approved");
        voucherService.approve(v6.getId(), "Chief Accountant", "Final approval");
        voucherService.pay(v6.getId(), new PayVoucherCommand(po2.getTotalAmount(), LocalDate.now(),
                "1200/001", "EFT-2026-0001", "Finance Manager"));
        // Direct voucher rejected
        Voucher v7 = voucherService.createDirect(new CreateVoucherCommand(departmentId, LocalDate.now(),
                "Staff refreshments claim", "Finance Officer", "Operational", "Direct",
                "Catering Express", "CAT-001", voteCode, "NO", "1200/001", "NO",
                new BigDecimal("350"), null, null, LocalDate.now(), null));
        voucherService.reject(v7.getId(), "Finance Manager", "Budget line not justified");
        log.info("[demo-seed] Vouchers: 7 seeded at stages 1-4 pending, APPROVED, PAID and REJECTED");
    }
}
