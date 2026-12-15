package com.edupack.financialcore.api;

import com.edupack.financialcore.Model.VoteLedger;
import com.edupack.financialcore.services.VoteLineService;
import com.edupack.financialcore.services.commands.PostVoteLedgerCommand;
import com.edupack.financialcore.services.commands.SaveVoteLineCommand;
import com.edupack.financialcore.services.dto.DepartmentBudgetView;
import com.edupack.financialcore.services.dto.VoteLineView;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Tag(name = "Finance Vote Lines")
@RequestMapping("/v1/finance/vote-lines")
@RequiredArgsConstructor
public class VoteLineController {

    private final VoteLineService voteLineService;

    @GetMapping
    @Operation(summary = "List vote lines with derived balances")
    public List<VoteLineView> list(@RequestParam(defaultValue = "false") boolean activeOnly,
                                   @RequestParam(required = false) String search,
                                   @RequestParam(required = false) Long costCenterId,
                                   @RequestParam(required = false) Long fiscalYearId) {
        return voteLineService.list(activeOnly, search, costCenterId, fiscalYearId);
    }

    @GetMapping("/all")
    @Operation(summary = "List active vote lines with derived balances (shared picker)")
    public List<VoteLineView> listActive() {
        return voteLineService.list(true, null, null, null);
    }

    @GetMapping("/department-summary")
    @Operation(summary = "Department budget roll-up: departments -> cost centres -> vote lines")
    public List<DepartmentBudgetView> departmentSummary(
            @RequestParam(required = false) Long fiscalYearId) {
        return voteLineService.departmentBudgets(fiscalYearId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a vote line")
    public VoteLineView get(@PathVariable Long id) {
        return voteLineService.getView(id);
    }

    @PostMapping
    @Operation(summary = "Create a vote line")
    public ResponseEntity<VoteLineView> create(@RequestBody SaveVoteLineCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED).body(voteLineService.create(command));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a vote line")
    public VoteLineView update(@PathVariable Long id, @RequestBody SaveVoteLineCommand command) {
        return voteLineService.update(id, command);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a vote line")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        voteLineService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/ledger")
    @Operation(summary = "List ledger entries for a vote line")
    public List<VoteLedger> ledger(@PathVariable Long id) {
        return voteLineService.ledger(id);
    }

    @PostMapping("/{id}/ledger")
    @Operation(summary = "Post a debit or credit ledger entry against a vote line")
    public ResponseEntity<VoteLedger> postEntry(@PathVariable Long id,
                                                @RequestBody PostVoteLedgerCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED).body(voteLineService.postEntry(id, command));
    }
}
