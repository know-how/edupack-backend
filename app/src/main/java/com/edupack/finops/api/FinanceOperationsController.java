package com.edupack.finops.api;

import com.edupack.finops.models.FiscalReceipt;
import com.edupack.finops.models.PaymentGatewayTransaction;
import com.edupack.finops.models.PaymentPlanRecord;
import com.edupack.finops.models.VoucherRecord;
import com.edupack.finops.repositories.FiscalReceiptRepository;
import com.edupack.finops.repositories.PaymentGatewayTransactionRepository;
import com.edupack.finops.repositories.PaymentPlanRecordRepository;
import com.edupack.finops.repositories.VoucherRecordRepository;
import com.edupack.parameters.currency.context.exchange.CurrencyExchangeRateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@Tag(name = "Finance Operations")
@RequestMapping("/v1/finops")
public class FinanceOperationsController {

    private final PaymentGatewayTransactionRepository gatewayRepository;
    private final FiscalReceiptRepository fiscalRepository;
    private final PaymentPlanRecordRepository planRepository;
    private final VoucherRecordRepository voucherRepository;
    private final CurrencyExchangeRateService exchangeRateService;

    public FinanceOperationsController(PaymentGatewayTransactionRepository gatewayRepository,
                                       FiscalReceiptRepository fiscalRepository,
                                       PaymentPlanRecordRepository planRepository,
                                       VoucherRecordRepository voucherRepository,
                                       CurrencyExchangeRateService exchangeRateService) {
        this.gatewayRepository = gatewayRepository;
        this.fiscalRepository = fiscalRepository;
        this.planRepository = planRepository;
        this.voucherRepository = voucherRepository;
        this.exchangeRateService = exchangeRateService;
    }

    // ---------------- Payment Gateway ----------------

    @GetMapping("/payment-gateway/transactions")
    public List<PaymentGatewayTransaction> gatewayTransactions() {
        return gatewayRepository.findByDeletedFalseOrderByCreatedDateDesc();
    }

    @PostMapping("/payment-gateway/transactions")
    public PaymentGatewayTransaction createGatewayTransaction(@RequestBody PaymentGatewayTransaction input) {
        input.setId(null);
        input.setActive(true);
        input.setDeleted(false);
        if (input.getStatus() == null || input.getStatus().isBlank()) {
            input.setStatus("PENDING");
        }
        applyRate(input);
        return gatewayRepository.save(input);
    }

    @PutMapping("/payment-gateway/transactions/{id}")
    public PaymentGatewayTransaction updateGatewayTransaction(@PathVariable Long id,
                                                              @RequestBody PaymentGatewayTransaction input) {
        input.setId(id);
        applyRate(input);
        return gatewayRepository.save(input);
    }

    @DeleteMapping("/payment-gateway/transactions/{id}")
    public void deleteGatewayTransaction(@PathVariable Long id) {
        gatewayRepository.deleteById(id);
    }

    // ---------------- Fiscalization ----------------

    @GetMapping("/fiscal-receipts")
    public List<FiscalReceipt> fiscalReceipts() {
        return fiscalRepository.findByDeletedFalseOrderByCreatedDateDesc();
    }

    @PostMapping("/fiscal-receipts")
    public FiscalReceipt createFiscalReceipt(@RequestBody FiscalReceipt input) {
        input.setId(null);
        input.setActive(true);
        input.setDeleted(false);
        if (input.getStatus() == null || input.getStatus().isBlank()) {
            input.setStatus("PENDING");
        }
        applyRate(input);
        return fiscalRepository.save(input);
    }

    @PutMapping("/fiscal-receipts/{id}")
    public FiscalReceipt updateFiscalReceipt(@PathVariable Long id, @RequestBody FiscalReceipt input) {
        input.setId(id);
        applyRate(input);
        return fiscalRepository.save(input);
    }

    @DeleteMapping("/fiscal-receipts/{id}")
    public void deleteFiscalReceipt(@PathVariable Long id) {
        fiscalRepository.deleteById(id);
    }

    // ---------------- Payment Plans ----------------

    @GetMapping("/payment-plans")
    public List<PaymentPlanRecord> paymentPlans() {
        return planRepository.findByDeletedFalseOrderByCreatedDateDesc();
    }

    @PostMapping("/payment-plans")
    public PaymentPlanRecord createPaymentPlan(@RequestBody PaymentPlanRecord input) {
        input.setId(null);
        input.setActive(true);
        input.setDeleted(false);
        if (input.getStatus() == null || input.getStatus().isBlank()) {
            input.setStatus("DRAFT");
        }
        applyRate(input);
        return planRepository.save(input);
    }

    @PutMapping("/payment-plans/{id}")
    public PaymentPlanRecord updatePaymentPlan(@PathVariable Long id, @RequestBody PaymentPlanRecord input) {
        input.setId(id);
        applyRate(input);
        return planRepository.save(input);
    }

    @DeleteMapping("/payment-plans/{id}")
    public void deletePaymentPlan(@PathVariable Long id) {
        planRepository.deleteById(id);
    }

    // ---------------- Vouchers ----------------

    @GetMapping("/vouchers")
    public List<VoucherRecord> vouchers() {
        return voucherRepository.findByDeletedFalseOrderByCreatedDateDesc();
    }

    @PostMapping("/vouchers")
    public VoucherRecord createVoucher(@RequestBody VoucherRecord input) {
        input.setId(null);
        input.setActive(true);
        input.setDeleted(false);
        if (input.getStatus() == null || input.getStatus().isBlank()) {
            input.setStatus("DRAFT");
        }
        applyRate(input);
        return voucherRepository.save(input);
    }

    @PutMapping("/vouchers/{id}")
    public VoucherRecord updateVoucher(@PathVariable Long id, @RequestBody VoucherRecord input) {
        input.setId(id);
        applyRate(input);
        return voucherRepository.save(input);
    }

    @DeleteMapping("/vouchers/{id}")
    public void deleteVoucher(@PathVariable Long id) {
        voucherRepository.deleteById(id);
    }

    @GetMapping("/overview")
    @Operation(summary = "Cross-module finance operations metrics")
    public Map<String, Object> overview() {
        Map<String, Object> metrics = new LinkedHashMap<>();
        metrics.put("gatewayTransactions", gatewayRepository.count());
        metrics.put("fiscalReceipts", fiscalRepository.count());
        metrics.put("paymentPlans", planRepository.count());
        metrics.put("vouchers", voucherRepository.count());
        return metrics;
    }

    private void applyRate(PaymentGatewayTransaction transaction) {
        var rate = rate(transaction.getCurrency(), transaction.getTransactionDate());
        transaction.setExchangeRate(rate.rate());
        transaction.setExchangeRateVersionId(rate.versionId());
        transaction.setBaseAmount(transaction.getAmount().multiply(rate.rate()));
    }

    private void applyRate(FiscalReceipt receipt) {
        var rate = rate(receipt.getCurrency(), receipt.getIssuedAt());
        receipt.setExchangeRate(rate.rate());
        receipt.setExchangeRateVersionId(rate.versionId());
        receipt.setBaseAmount(receipt.getAmount().multiply(rate.rate()));
    }

    private void applyRate(PaymentPlanRecord plan) {
        var rate = rate(plan.getCurrency(), plan.getStartDate());
        plan.setExchangeRate(rate.rate());
        plan.setExchangeRateVersionId(rate.versionId());
        plan.setBaseAmount(plan.getTotalAmount().multiply(rate.rate()));
    }

    private void applyRate(VoucherRecord voucher) {
        var rate = rate(voucher.getCurrency(), voucher.getVoucherDate());
        voucher.setExchangeRate(rate.rate());
        voucher.setExchangeRateVersionId(rate.versionId());
        voucher.setBaseAmount(voucher.getAmount().multiply(rate.rate()));
    }

    private CurrencyExchangeRateService.ExchangeRateSnapshot rate(String currency, LocalDate date) {
        return exchangeRateService.resolve(currency, date == null ? LocalDate.now() : date);
    }
}
