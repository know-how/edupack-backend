package com.edupack.financialcore.Repositories;

import com.edupack.financialcore.Model.VoteLedger;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VoteLedgerRepository extends JpaRepository<VoteLedger, Long> {

    List<VoteLedger> findByVoteLineIdOrderByIdDesc(Long voteLineId);

    List<VoteLedger> findByVoteLineIdAndDeletedFalseOrderByIdDesc(Long voteLineId);

    List<VoteLedger> findBySourceIgnoreCaseAndExternalDocAndDeletedFalseOrderByIdAsc(
            String source, String externalDoc);
}
