package com.edupack.finops.api;

import com.edupack.finops.models.ProcurementPurchaseOrderRecord;
import com.edupack.finops.models.ProcurementRequisitionRecord;
import com.edupack.finops.repositories.ProcurementPurchaseOrderRecordRepository;
import com.edupack.finops.repositories.ProcurementRequisitionRecordRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@Tag(name = "Procurement Operations")
@RequestMapping("/v1/finops/procurement")
public class ProcurementRecordsController {

    private final ProcurementRequisitionRecordRepository requisitionRepository;
    private final ProcurementPurchaseOrderRecordRepository orderRepository;

    public ProcurementRecordsController(ProcurementRequisitionRecordRepository requisitionRepository,
                                        ProcurementPurchaseOrderRecordRepository orderRepository) {
        this.requisitionRepository = requisitionRepository;
        this.orderRepository = orderRepository;
    }

    @GetMapping("/overview")
    public Map<String, Object> overview() {
        Map<String, Object> metrics = new LinkedHashMap<>();
        metrics.put("requisitions", requisitionRepository.count());
        metrics.put("purchaseOrders", orderRepository.count());
        return metrics;
    }

    @GetMapping("/requisitions")
    public List<ProcurementRequisitionRecord> requisitions() {
        return requisitionRepository.findByDeletedFalseOrderByCreatedDateDesc();
    }

    @PostMapping("/requisitions")
    public ProcurementRequisitionRecord createRequisition(@RequestBody ProcurementRequisitionRecord input) {
        input.setId(null);
        input.setActive(true);
        input.setDeleted(false);
        return requisitionRepository.save(input);
    }

    @PutMapping("/requisitions/{id}")
    public ProcurementRequisitionRecord updateRequisition(@PathVariable Long id,
                                                          @RequestBody ProcurementRequisitionRecord input) {
        input.setId(id);
        return requisitionRepository.save(input);
    }

    @DeleteMapping("/requisitions/{id}")
    public void deleteRequisition(@PathVariable Long id) {
        requisitionRepository.deleteById(id);
    }

    @GetMapping("/purchase-orders")
    public List<ProcurementPurchaseOrderRecord> purchaseOrders() {
        return orderRepository.findByDeletedFalseOrderByCreatedDateDesc();
    }

    @PostMapping("/purchase-orders")
    public ProcurementPurchaseOrderRecord createOrder(@RequestBody ProcurementPurchaseOrderRecord input) {
        input.setId(null);
        input.setActive(true);
        input.setDeleted(false);
        return orderRepository.save(input);
    }

    @PutMapping("/purchase-orders/{id}")
    public ProcurementPurchaseOrderRecord updateOrder(@PathVariable Long id,
                                                      @RequestBody ProcurementPurchaseOrderRecord input) {
        input.setId(id);
        return orderRepository.save(input);
    }

    @DeleteMapping("/purchase-orders/{id}")
    public void deleteOrder(@PathVariable Long id) {
        orderRepository.deleteById(id);
    }
}
