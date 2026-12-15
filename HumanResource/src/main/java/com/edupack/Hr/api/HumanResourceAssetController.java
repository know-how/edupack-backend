package com.edupack.Hr.api;

import com.edupack.Hr.context.Models.HumanResourceAsset;
import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Hr.context.Repositories.HumanResourceAssetRepository;
import com.edupack.Hr.context.Repositories.HumanResourceEmployeeRepository;
import com.edupack.commons.exceptions.InvalidRequestException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

@RestController
@RequestMapping("/v1/hr/assets")
@Tag(name = "Human Resource Assets")
@RequiredArgsConstructor
public class HumanResourceAssetController {

    private final HumanResourceAssetRepository assetRepository;
    private final HumanResourceEmployeeRepository employeeRepository;

    @GetMapping("/all")
    @Operation(summary = "Get all assets")
    public List<HumanResourceAsset> all() {
        return assetRepository.findAllByDeletedIsFalseOrderByNameAsc();
    }

    @GetMapping("/pageable")
    @Operation(summary = "Get paginated assets")
    public Page<HumanResourceAsset> page(@RequestParam(defaultValue = "0") int page,
                                         @RequestParam(defaultValue = "10") int size,
                                         @RequestParam(defaultValue = "") String searchQuery,
                                         @RequestParam(defaultValue = "id,asc") String[] sort) {
        String field = sort != null && sort.length > 0 && !sort[0].isBlank() ? sort[0] : "id";
        String direction = sort != null && sort.length > 1 ? sort[1] : "asc";
        Sort.Direction dir = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(Math.max(page, 0), size <= 0 ? 10 : size, Sort.by(dir, field));
        return assetRepository.search(searchQuery == null ? "" : searchQuery, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get asset by id")
    public HumanResourceAsset byId(@PathVariable long id) {
        return find(id);
    }

    @PostMapping("/create")
    @Operation(summary = "Create asset")
    public HumanResourceAsset create(@RequestBody AssetCommand command) {
        HumanResourceAsset asset = new HumanResourceAsset();
        apply(asset, command, true);
        return assetRepository.save(asset);
    }

    @PutMapping("/update/{id}")
    @Operation(summary = "Update asset")
    public HumanResourceAsset update(@PathVariable long id, @RequestBody AssetCommand command) {
        HumanResourceAsset asset = find(id);
        apply(asset, command, false);
        return assetRepository.save(asset);
    }

    @DeleteMapping("/soft-delete/{id}")
    @Operation(summary = "Soft delete asset")
    public void softDelete(@PathVariable long id) {
        HumanResourceAsset asset = find(id);
        asset.setDeleted(true);
        assetRepository.save(asset);
    }

    private HumanResourceAsset find(long id) {
        return assetRepository.findById(id)
                .orElseThrow(() -> new InvalidRequestException("Asset " + id + " does not exist"));
    }

    private void apply(HumanResourceAsset asset, AssetCommand command, boolean creating) {
        if (command.getName() == null || command.getName().isBlank()) {
            throw new InvalidRequestException("Asset name should be provided");
        }
        if (command.getCode() == null || command.getCode().isBlank()) {
            throw new InvalidRequestException("Asset code should be provided");
        }

        String code = command.getCode().trim();
        boolean duplicate = creating
                ? assetRepository.existsByCode(code)
                : assetRepository.existsByCodeAndIdIsNot(code, asset.getId());
        if (duplicate) {
            throw new InvalidRequestException("Another asset already uses code " + code);
        }

        asset.setName(command.getName().trim());
        asset.setCode(code);
        asset.setSerialNumber(command.getSerialNumber());
        asset.setCategory(command.getCategory());
        asset.setStatus(command.getStatus() == null || command.getStatus().isBlank() ? "IN_USE" : command.getStatus());
        asset.setNotes(command.getNotes());
        asset.setAssignedDate(parseDate(command.getAssignedDate()));

        if (command.getEmployeeId() != null) {
            HumanResourceEmployee employee = employeeRepository.findById(command.getEmployeeId())
                    .orElseThrow(() -> new InvalidRequestException("Employee " + command.getEmployeeId() + " does not exist"));
            asset.setEmployee(employee);
        } else {
            asset.setEmployee(null);
        }
    }

    private LocalDate parseDate(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(value.substring(0, Math.min(value.length(), 10)));
        } catch (DateTimeParseException ex) {
            throw new InvalidRequestException("Assigned date is not valid");
        }
    }

    @Data
    public static class AssetCommand {
        private String name;
        private String code;
        private String serialNumber;
        private String category;
        private String status;
        private String assignedDate;
        private String notes;
        private Long employeeId;
    }
}
