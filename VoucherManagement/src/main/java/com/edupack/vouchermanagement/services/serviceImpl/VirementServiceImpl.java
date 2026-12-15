package com.edupack.vouchermanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.financialcore.Model.VoteLine;
import com.edupack.financialcore.services.VoteLineService;
import com.edupack.vouchermanagement.Model.VoucherVirement;
import com.edupack.vouchermanagement.Repositories.VoucherVirementRepository;
import com.edupack.vouchermanagement.services.VirementService;
import com.edupack.vouchermanagement.services.commands.CreateVirementCommand;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class VirementServiceImpl implements VirementService {

    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_APPROVED = "APPROVED";
    private static final String STATUS_REJECTED = "REJECTED";
    private static final String SOURCE_VIREMENT = "VIREMENT";
    private static final String LEDGER_POSTED = "POSTED";

    private final VoucherVirementRepository virementRepository;
    private final VoteLineService voteLineService;

    @Override
    public VoucherVirement create(CreateVirementCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Virement payload is required");
        }
        if (command.amount() == null || command.amount().signum() <= 0) {
            throw new InvalidRequestException("Virement amount is required and must be greater than zero");
        }
        String debitCode = trimToNull(command.debitVoteCode());
        String creditCode = trimToNull(command.creditVoteCode());
        if (debitCode == null || creditCode == null) {
            throw new InvalidRequestException("Both debit and credit vote lines are required for a virement");
        }
        if (debitCode.equalsIgnoreCase(creditCode)) {
            throw new InvalidRequestException("Debit and credit vote lines must be different");
        }
        VoteLine debitLine = voteLineService.requireActiveByCode(debitCode);
        voteLineService.requireActiveByCode(creditCode);
        BigDecimal available = voteLineService.availableBalance(debitLine.getId());
        if (available.compareTo(command.amount()) < 0) {
            throw new InvalidRequestException("Insufficient balance on debit vote line " + debitLine.getVoteCode()
                    + ": available " + available.toPlainString()
                    + ", required " + command.amount().toPlainString());
        }
        VoucherVirement virement = new VoucherVirement();
        virement.setAmount(command.amount());
        virement.setDebitVoteCode(debitLine.getVoteCode());
        virement.setCreditVoteCode(creditCode);
        virement.setDescription(trimToNull(command.description()));
        virement.setStatus(STATUS_PENDING);
        virement.setAuthorisedBy(trimToNull(command.authorisedBy()));
        virement.setActive(true);
        virement.setDeleted(false);
        return virementRepository.save(virement);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VoucherVirement> list(String status) {
        if (StringUtils.hasText(status)) {
            return virementRepository.findByStatusIgnoreCaseAndDeletedFalseOrderByIdDesc(status.trim());
        }
        return virementRepository.findByDeletedFalseOrderByIdDesc();
    }

    @Override
    public VoucherVirement approve(Long id, String authorisedBy) {
        VoucherVirement virement = requireVirement(id);
        if (!STATUS_PENDING.equals(virement.getStatus())) {
            throw new InvalidRequestException("Virement " + id + " is not PENDING");
        }
        virement.setStatus(STATUS_APPROVED);
        if (StringUtils.hasText(authorisedBy)) {
            virement.setAuthorisedBy(authorisedBy.trim());
        }
        virement = virementRepository.save(virement);

        VoteLine debitLine = voteLineService.requireActiveByCode(virement.getDebitVoteCode());
        VoteLine creditLine = voteLineService.requireActiveByCode(virement.getCreditVoteCode());
        BigDecimal amount = virement.getAmount();
        String description = "Virement #" + virement.getId()
                + (StringUtils.hasText(virement.getDescription()) ? " - " + virement.getDescription() : "");
        voteLineService.recordDebit(debitLine, amount, SOURCE_VIREMENT, String.valueOf(virement.getId()),
                LEDGER_POSTED, description, LocalDate.now());
        voteLineService.recordCredit(creditLine, amount, SOURCE_VIREMENT, String.valueOf(virement.getId()),
                LEDGER_POSTED, description, LocalDate.now());
        return virement;
    }

    @Override
    public VoucherVirement reject(Long id, String authorisedBy) {
        VoucherVirement virement = requireVirement(id);
        if (!STATUS_PENDING.equals(virement.getStatus())) {
            throw new InvalidRequestException("Virement " + id + " is not PENDING");
        }
        virement.setStatus(STATUS_REJECTED);
        if (StringUtils.hasText(authorisedBy)) {
            virement.setAuthorisedBy(authorisedBy.trim());
        }
        return virementRepository.save(virement);
    }

    private VoucherVirement requireVirement(Long id) {
        if (id == null) {
            throw new InvalidRequestException("Virement id is required");
        }
        VoucherVirement virement = virementRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Virement not found: " + id));
        if (virement.isDeleted()) {
            throw new RecordNotFoundException("Virement not found: " + id);
        }
        return virement;
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
