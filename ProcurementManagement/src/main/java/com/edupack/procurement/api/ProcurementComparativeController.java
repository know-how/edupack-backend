package com.edupack.procurement.api;

import com.edupack.procurement.Model.ProcurementComparativeSchedule;
import com.edupack.procurement.Model.ProcurementOrderHeader;
import com.edupack.procurement.services.ComparativeService;
import com.edupack.procurement.services.commands.CreateComparativeCommand;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Tag(name = "Procurement")
@RequestMapping("/v1/procurement")
@RequiredArgsConstructor
public class ProcurementComparativeController {

    private final ComparativeService comparativeService;

    @GetMapping("/rfqs/{rfqId}/comparative")
    @Operation(summary = "List comparative schedules for an RFQ")
    public List<ProcurementComparativeSchedule> findByRfq(@PathVariable Long rfqId) {
        return comparativeService.findByRfq(rfqId);
    }

    @GetMapping("/comparative")
    @Operation(summary = "List comparative schedules for an RFQ by query parameter")
    public List<ProcurementComparativeSchedule> findByRfqQuery(@RequestParam Long rfqId) {
        return comparativeService.findByRfq(rfqId);
    }

    @PostMapping("/rfq-lines/{lineId}/comparative")
    @Operation(summary = "Record a supplier quote against an RFQ line")
    public ResponseEntity<ProcurementComparativeSchedule> record(
            @PathVariable Long lineId,
            @RequestBody CreateComparativeCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(comparativeService.recordComparative(lineId, command));
    }

    @PostMapping("/comparative/{id}/recommend")
    @Operation(summary = "Recommend a comparative quote")
    public ProcurementComparativeSchedule recommend(@PathVariable Long id) {
        return comparativeService.recommend(id);
    }

    @PostMapping("/comparative/{id}/award")
    @Operation(summary = "Award a comparative quote and create a purchase order")
    public ResponseEntity<ProcurementOrderHeader> award(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.CREATED).body(comparativeService.award(id));
    }
}
