package com.edupack.assetmanagement.api;

import com.edupack.assetmanagement.Model.Asset;
import com.edupack.assetmanagement.Model.AssetDisposal;
import com.edupack.assetmanagement.Model.AssetMaintenance;
import com.edupack.assetmanagement.services.AssetService;
import com.edupack.assetmanagement.services.commands.CreateAssetCommand;
import com.edupack.assetmanagement.services.commands.DisposeAssetCommand;
import com.edupack.assetmanagement.services.commands.MaintainAssetCommand;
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
            @RequestParam(defaultValue = "id,desc") String[] sort) {
        Pageable pageable = buildPageable(page, size, sort);
        return ResponseEntity.ok(
                assetService.list(pageable, searchQuery, status, locationId, groupId));
    }

    @Operation(summary = "Get an asset")
    @GetMapping("/{id}")
    public ResponseEntity<Asset> get(@PathVariable Long id) {
        return ResponseEntity.ok(assetService.get(id));
    }

    @Operation(summary = "Register an asset")
    @PostMapping({"", "/"})
    public ResponseEntity<Asset> register(@RequestBody CreateAssetCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(assetService.register(command));
    }

    @Operation(summary = "Update an asset")
    @PutMapping("/{id}")
    public ResponseEntity<Asset> update(@PathVariable Long id,
                                        @RequestBody UpdateAssetCommand command) {
        return ResponseEntity.ok(assetService.update(id, command));
    }

    @Operation(summary = "Record asset maintenance")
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

    @Operation(summary = "Dispose an asset")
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

    @Operation(summary = "Asset management dashboard counts")
    @GetMapping("/dashboard")
    public ResponseEntity<AssetService.DashboardStats> dashboard() {
        return ResponseEntity.ok(assetService.dashboard());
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
