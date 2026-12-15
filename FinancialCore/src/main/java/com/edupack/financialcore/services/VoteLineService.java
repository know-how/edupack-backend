package com.edupack.financialcore.services;

import com.edupack.financialcore.Model.VoteLedger;
import com.edupack.financialcore.Model.VoteLine;
import com.edupack.financialcore.services.commands.PostVoteLedgerCommand;
import com.edupack.financialcore.services.commands.SaveVoteLineCommand;
import com.edupack.financialcore.services.dto.DepartmentBudgetView;
import com.edupack.financialcore.services.dto.VoteLineView;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface VoteLineService {

    List<VoteLineView> list(boolean activeOnly, String search, Long costCenterId, Long fiscalYearId);

    VoteLineView getView(Long id);

    VoteLine requireEntity(Long id);

    VoteLine requireActiveByCode(String voteCode);

    VoteLineView create(SaveVoteLineCommand command);

    VoteLineView update(Long id, SaveVoteLineCommand command);

    void delete(Long id);

    List<VoteLedger> ledger(Long voteLineId);

    VoteLedger postEntry(Long voteLineId, PostVoteLedgerCommand command);

    BigDecimal availableBalance(Long voteLineId);

    List<DepartmentBudgetView> departmentBudgets(Long fiscalYearId);

    VoteLedger recordDebit(VoteLine voteLine, BigDecimal amount, String source, String externalDoc,
                           String status, String description, LocalDate transactionDate);

    VoteLedger recordCredit(VoteLine voteLine, BigDecimal amount, String source, String externalDoc,
                            String status, String description, LocalDate transactionDate);

    void markPosted(String source, String externalDoc);

    void reverseEntries(String source, String externalDoc);
}
