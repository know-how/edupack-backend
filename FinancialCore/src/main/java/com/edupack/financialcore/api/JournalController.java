package com.edupack.financialcore.api;

import com.edupack.financialcore.Model.JournalEntry;
import com.edupack.financialcore.Model.JournalEntryLine;
import com.edupack.financialcore.services.PostingService;
import com.edupack.financialcore.services.commands.PostJournalCommand;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * General-ledger posting endpoints. All endpoints sit behind the standard
 * JWT security chain (no permitAll rules) — see the app's Security configuration.
 */
@RestController
@Tag(name = "Financial Core")
@RequestMapping("/v1/financials")
@AllArgsConstructor
public class JournalController {

    private final PostingService postingService;

    @PostMapping("/journals/post")
    @Operation(summary = "Post a balanced journal entry against an OPEN fiscal year")
    public JournalEntry postJournal(@RequestBody PostJournalCommand command) {
        return postingService.post(command);
    }

    @GetMapping("/journals/{id}")
    @Operation(summary = "Get a journal entry by id")
    public JournalEntry getJournal(@PathVariable Long id) {
        return postingService.findById(id);
    }

    @GetMapping("/journals")
    @Operation(summary = "List journal entries (pageable)")
    public Page<JournalEntry> listJournals(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,asc") String[] sort) {
        Sort sorting = Sort.by(Sort.Direction.fromString(sort[1]), sort[0]);
        if (sort.length > 2) {
            for (int i = 2; i < sort.length; i += 2) {
                sorting = sorting.and(Sort.by(Sort.Direction.fromString(sort[i + 1]), sort[i]));
            }
        }
        Pageable pageable = PageRequest.of(page, size, sorting);
        return postingService.findAll(pageable);
    }

    @GetMapping("/journals/{id}/lines")
    @Operation(summary = "Get the lines of a journal entry")
    public List<JournalEntryLine> getJournalLines(@PathVariable Long id) {
        return postingService.findLines(id);
    }
}
