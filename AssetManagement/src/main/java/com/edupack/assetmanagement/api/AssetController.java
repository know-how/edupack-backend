package com.edupack.assetmanagement.api;

import com.edupack.assetmanagement.Model.Asset;
import com.edupack.assetmanagement.Model.AssetBookTransaction;
import com.edupack.assetmanagement.Model.AssetDisposal;
import com.edupack.assetmanagement.Model.AssetImpairment;
import com.edupack.assetmanagement.Model.AssetMaintenance;
import com.edupack.assetmanagement.Model.AssetTransfer;
import com.edupack.assetmanagement.services.AssetAccountingService;
import com.edupack.assetmanagement.services.AssetService;
import com.edupack.assetmanagement.services.commands.ApproveAssetTransferCommand;
import com.edupack.assetmanagement.services.commands.CreateAssetCommand;
import com.edupack.assetmanagement.services.commands.CreateAssetTransferCommand;
import com.edupack.assetmanagement.services.commands.DisposeAssetCommand;
import com.edupack.assetmanagement.services.commands.ExecuteAssetTransferCommand;
import com.edupack.assetmanagement.services.commands.ImpairAssetCommand;
import com.edupack.assetmanagement.services.commands.MaintainAssetCommand;
import com.edupack.assetmanagement.services.commands.RejectAssetTransferCommand;
import com.edupack.assetmanagement.services.commands.RunDepreciationCommand;
import com.edupack.assetmanagement.services.commands.UpdateAssetCommand;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@Tag(name = "Asset Management")
@RequestMapping("/v1/assets")
@RequiredArgsConstructor
public class AssetController {

    private final AssetService assetService;

    @Operation(summary = "List assets")
    @GetMapping({"", "/"})
    public ResponseEntity<Page<Asset>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String searchQuery,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long locationId,
            @RequestParam(required = false) Long groupId,
            @RequestParam(required = false) Long campusId,
            @RequestParam(defaultValue = "id,desc") String[] sort) {
        Pageable pageable = buildPageable(page, size, sort);
        return ResponseEntity.ok(
                assetService.list(pageable, searchQuery, status, locationId, groupId, campusId));
    }

    @Operation(summary = "Get an asset")
    @GetMapping("/{id}")
    public ResponseEntity<Asset> get(@PathVariable Long id) {
        return ResponseEntity.ok(assetService.get(id));
    }

    @Operation(summary = "Register an asset (posts capitalisation journal when capitalised)")
    @PostMapping({"", "/"})
    public ResponseEntity<Asset> register(@RequestBody CreateAssetCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(assetService.register(command));
    }

    @Operation(summary = "Update an asset (movement must use the transfer workflow)")
    @PutMapping("/{id}")
    public ResponseEntity<Asset> update(@PathVariable Long id,
                                        @RequestBody UpdateAssetCommand command) {
        return ResponseEntity.ok(assetService.update(id, command));
    }

    @Operation(summary = "Record asset maintenance (capitalised or expensed in the GL)")
    @PostMapping("/{id}/maintenance")
    public ResponseEntity<AssetMaintenance> maintain(@PathVariable Long id,
                                                     @RequestBody MaintainAssetCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(assetService.maintain(id, command));
    }

    @Operation(summary = "List asset maintenance records")
    @GetMapping("/{id}/maintenance")
    public ResponseEntity<List<AssetMaintenance>> listMaintenance(@PathVariable Long id) {
        return ResponseEntity.ok(assetService.listMaintenance(id));
    }

    @Operation(summary = "Dispose an asset (derecognises cost and recognises gain/loss)")
    @PostMapping("/{id}/dispose")
    public ResponseEntity<AssetDisposal> dispose(@PathVariable Long id,
                                                  @RequestBody DisposeAssetCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(assetService.dispose(id, command));
    }

    @Operation(summary = "List asset disposals")
    @GetMapping("/disposals")
    public ResponseEntity<Page<AssetDisposal>> listDisposals(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,desc") String[] sort) {
        Pageable pageable = buildPageable(page, size, sort);
        return ResponseEntity.ok(assetService.listDisposals(pageable));
    }

    @Operation(summary = "Asset management dashboard counts and book values")
    @GetMapping("/dashboard")
    public ResponseEntity<AssetService.DashboardStats> dashboard() {
        return ResponseEntity.ok(assetService.dashboard());
    }

    // ---- Impairment -----------------------------------------------------------

    @Operation(summary = "Record an asset impairment")
    @PostMapping("/{id}/impair")
    public ResponseEntity<AssetImpairment> impair(@PathVariable Long id,
                                                  @RequestBody ImpairAssetCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED).body(assetService.impair(id, command));
    }

    @Operation(summary = "List asset impairments")
    @GetMapping("/{id}/impairments")
    public ResponseEntity<List<AssetImpairment>> listImpairments(@PathVariable Long id) {
        return ResponseEntity.ok(assetService.listImpairments(id));
    }

    // ---- Depreciation ---------------------------------------------------------

    @Operation(summary = "Run period depreciation for all eligible capitalised assets")
    @PostMapping("/depreciation/run")
    public ResponseEntity<AssetService.DepreciationRunResult> runDepreciation(
            @RequestBody(required = false) RunDepreciationCommand command) {
        return ResponseEntity.ok(assetService.runDepreciation(
                command == null ? new RunDepreciationCommand(null, null) : command));
    }

    // ---- Transfers ------------------------------------------------------------

    @Operation(summary = "Request a cross-campus / inter-department transfer")
    @PostMapping("/{id}/transfers")
    public ResponseEntity<AssetTransfer> requestTransfer(@PathVariable Long id,
                                                         @RequestBody CreateAssetTransferCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(assetService.requestTransfer(id, command));
    }

    @Operation(summary = "List transfer requests for an asset")
    @GetMapping("/{id}/transfers")
    public ResponseEntity<List<AssetTransfer>> listAssetTransfers(@PathVariable Long id) {
        return ResponseEntity.ok(assetService.listAssetTransfers(id));
    }

    @Operation(summary = "List all asset transfer requests")
    @GetMapping("/transfers")
    public ResponseEntity<Page<AssetTransfer>> listTransfers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,desc") String[] sort) {
        Pageable pageable = buildPageable(page, size, sort);
        return ResponseEntity.ok(assetService.listTransfers(pageable));
    }

    @Operation(summary = "Approve a transfer request (approval must precede the effective date)")
    @PostMapping("/transfers/{transferId}/approve")
    public ResponseEntity<AssetTransfer> approveTransfer(@PathVariable Long transferId,
                                                         @RequestBody ApproveAssetTransferCommand command) {
        return ResponseEntity.ok(assetService.approveTransfer(transferId, command));
    }

    @Operation(summary = "Reject a transfer request")
    @PostMapping("/transfers/{transferId}/reject")
    public ResponseEntity<AssetTransfer> rejectTransfer(@PathVariable Long transferId,
                                                        @RequestBody RejectAssetTransferCommand command) {
        return ResponseEntity.ok(assetService.rejectTransfer(transferId, command));
    }

    @Operation(summary = "Execute an approved transfer (updates dimensions and posts reallocation journals)")
    @PostMapping("/transfers/{transferId}/execute")
    public ResponseEntity<AssetTransfer> executeTransfer(@PathVariable Long transferId,
                                                         @RequestBody(required = false) ExecuteAssetTransferCommand command) {
        return ResponseEntity.ok(assetService.executeTransfer(transferId,
                command == null ? new ExecuteAssetTransferCommand(null, null) : command));
    }

    // ---- Ledger & reconciliation ----------------------------------------------

    @Operation(summary = "Asset sub-ledger transactions linked to posted journal entries")
    @GetMapping("/{id}/ledger")
    public ResponseEntity<List<AssetBookTransaction>> ledger(@PathVariable Long id) {
        return ResponseEntity.ok(assetService.ledger(id));
    }

    @Operation(summary = "Reconcile the physical asset register with general-ledger control accounts")
    @GetMapping("/reconciliation")
    public ResponseEntity<AssetAccountingService.ReconciliationReport> reconciliation(
            @RequestParam(required = false) Long fiscalYearId) {
        return ResponseEntity.ok(assetService.reconciliation(fiscalYearId));
    }

    private Pageable buildPageable(int page, int size, String[] sort) {
        Sort sorting = Sort.by(Sort.Direction.DESC, "id");
        if (sort != null && sort.length > 0) {
            List<Sort.Order> orders = new ArrayList<>();
            if (sort.length == 1) {
                String[] parts = sort[0].split(",");
                Sort.Direction direction = parts.length > 1
                        ? Sort.Direction.fromString(parts[1])
                        : Sort.Direction.ASC;
                orders.add(new Sort.Order(direction, parts[0]));
            } else {
                for (int i = 0; i + 1 < sort.length; i += 2) {
                    orders.add(new Sort.Order(Sort.Direction.fromString(sort[i + 1]), sort[i]));
                }
            }
            if (!orders.isEmpty()) {
                sorting = Sort.by(orders);
            }
        }
        return PageRequest.of(page, size, sorting);
    }
}
