package com.edupack.financialcore.Repositories;

import com.edupack.financialcore.Model.VoteLine;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VoteLineRepository extends JpaRepository<VoteLine, Long> {

    List<VoteLine> findByDeletedFalseOrderByVoteCodeAsc();

    List<VoteLine> findByDeletedFalseAndActiveTrueOrderByVoteCodeAsc();

    Optional<VoteLine> findByIdAndDeletedFalse(Long id);

    Optional<VoteLine> findByVoteCodeIgnoreCaseAndDeletedFalse(String voteCode);

    boolean existsByVoteCodeIgnoreCaseAndDeletedFalse(String voteCode);
}
