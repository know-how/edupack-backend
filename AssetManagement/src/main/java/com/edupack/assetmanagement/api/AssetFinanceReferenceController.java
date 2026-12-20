package com.edupack.assetmanagement.api;

import com.edupack.assetmanagement.Model.AssetPostingProfile;
import com.edupack.assetmanagement.services.AssetAccountingService;
import com.edupack.assetmanagement.services.commands.AssetPostingProfileCommand;
import com.edupack.financialcore.Model.ChartOfAccount;
import com.edupack.financialcore.Model.CostCenter;
import com.edupack.financialcore.Model.FinanceBudget;
import com.edupack.financialcore.Repositories.ChartOfAccountRepository;
import com.edupack.financialcore.Repositories.CostCenterRepository;
import com.edupack.financialcore.Repositories.FinanceBudgetRepository;
import com.edupack.parameters.campus.Models.Campus;
import com.edupack.parameters.campus.Repositories.CampusRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Comparator;
import java.util.List;

/**
 * Finance / organisation-structure reference data exposed under the asset
 * management route so asset users can select campuses (created in Parameters),
 * cost centres, budgets, ledger accounts and posting profiles.
 */
@RestController
@Tag(name = "Asset Management")
@RequestMapping("/v1/assets")
@RequiredArgsConstructor
public class AssetFinanceReferenceController {

    private final CampusRepository campusRepository;
    private final CostCenterRepository costCenterRepository;
    private final FinanceBudgetRepository budgetRepository;
    private final ChartOfAccountRepository chartOfAccountRepository;
    private final AssetAccountingService accountingService;

    @Operation(summary = "List campuses from the organisation structure")
    @GetMapping("/campuses")
    public ResponseEntity<List<Campus>> campuses() {
        List<Campus> campuses = campusRepository.findAll().stream()
                .filter(campus -> !campus.isDeleted())
                .sorted(Comparator.comparing(Campus::getName, String.CASE_INSENSITIVE_ORDER))
                .toList();
        return ResponseEntity.ok(campuses);
    }

    @Operation(summary = "List cost centres")
    @GetMapping("/cost-centers")
    public ResponseEntity<List<CostCenter>> costCenters() {
        return ResponseEntity.ok(costCenterRepository.findByDeletedFalseOrderByCodeAsc());
    }

    @Operation(summary = "List finance budgets")
    @GetMapping("/budgets")
    public ResponseEntity<List<FinanceBudget>> budgets() {
        return ResponseEntity.ok(budgetRepository.findByDeletedFalseOrderByCreatedDateDesc());
    }

    @Operation(summary = "List chart of accounts")
    @GetMapping("/account-numbers")
    public ResponseEntity<List<ChartOfAccount>> accountNumbers() {
        return ResponseEntity.ok(chartOfAccountRepository.findByDeletedFalseOrderByAccountNumberAsc());
    }

    @Operation(summary = "List asset posting profiles")
    @GetMapping("/posting-profiles")
    public ResponseEntity<List<AssetPostingProfile>> listProfiles() {
        return ResponseEntity.ok(accountingService.listProfiles());
    }

    @Operation(summary = "Create an asset posting profile")
    @PostMapping("/posting-profiles")
    public ResponseEntity<AssetPostingProfile> createProfile(@RequestBody AssetPostingProfileCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED).body(accountingService.saveProfile(null, command));
    }

    @Operation(summary = "Update an asset posting profile")
    @PutMapping("/posting-profiles/{id}")
    public ResponseEntity<AssetPostingProfile> updateProfile(@PathVariable Long id,
                                                             @RequestBody AssetPostingProfileCommand command) {
        return ResponseEntity.ok(accountingService.saveProfile(id, command));
    }
}
