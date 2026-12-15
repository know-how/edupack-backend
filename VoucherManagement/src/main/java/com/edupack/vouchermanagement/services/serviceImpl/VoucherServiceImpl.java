package com.edupack.vouchermanagement.services.serviceImpl;

import com.edupack.commons.enums.ApprovalStatus;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.financialcore.Model.VoteLine;
import com.edupack.financialcore.services.VoteLineService;
import com.edupack.vouchermanagement.Model.Voucher;
import com.edupack.vouchermanagement.Model.VoucherAttachment;
import com.edupack.vouchermanagement.Model.VoucherBankChange;
import com.edupack.vouchermanagement.Model.VoucherClassification;
import com.edupack.vouchermanagement.Model.VoucherHistory;
import com.edupack.vouchermanagement.Model.VoucherPayment;
import com.edupack.vouchermanagement.Model.VoucherStage;
import com.edupack.vouchermanagement.Repositories.VoucherAttachmentRepository;
import com.edupack.vouchermanagement.Repositories.VoucherBankChangeRepository;
import com.edupack.vouchermanagement.Repositories.VoucherClassificationRepository;
import com.edupack.vouchermanagement.Repositories.VoucherHistoryRepository;
import com.edupack.vouchermanagement.Repositories.VoucherPaymentRepository;
import com.edupack.vouchermanagement.Repositories.VoucherRepository;
import com.edupack.vouchermanagement.Repositories.VoucherStageRepository;
import com.edupack.vouchermanagement.services.VoucherDashboard;
import com.edupack.vouchermanagement.services.VoucherService;
import com.edupack.vouchermanagement.services.commands.AddVoucherAttachmentCommand;
import com.edupack.vouchermanagement.services.commands.CreateOrderVoucherCommand;
import com.edupack.vouchermanagement.services.commands.CreateVoucherClassificationCommand;
import com.edupack.vouchermanagement.services.commands.CreateVoucherCommand;
import com.edupack.vouchermanagement.services.commands.PayVoucherCommand;
import com.edupack.vouchermanagement.services.commands.RequestVoucherBankChangeCommand;
import com.edupack.vouchermanagement.services.commands.UpdateVoucherClassificationCommand;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
public class VoucherServiceImpl implements VoucherService {

    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_APPROVED = "APPROVED";
    private static final String STATUS_REJECTED = "REJECTED";
    private static final String STATUS_PAID = "PAID";
    private static final String STATUS_REVERSED = "REVERSED";
    private static final String STATUS_ACTIVE = "ACTIVE";

    private static final ApprovalStatus OUTCOME_INITIALIZED = ApprovalStatus.PENDING;
    private static final ApprovalStatus OUTCOME_APPROVED = ApprovalStatus.APPROVED;
    private static final ApprovalStatus OUTCOME_REJECTED = ApprovalStatus.REJECTED;
    private static final ApprovalStatus OUTCOME_PAID = ApprovalStatus.APPROVED;
    private static final ApprovalStatus OUTCOME_REVERSED = ApprovalStatus.RETURNED;

    private static final String YES = "yes";
    private static final String NO = "no";
    private static final String ORDER_VOUCHER_CATEGORY = "Order Voucher";
    private static final String VOTE_SOURCE_VOUCHER = "VOUCHER";
    private static final String VOTE_LEDGER_PENDING = "PENDING";

    private final VoucherRepository voucherRepository;
    private final VoucherStageRepository stageRepository;
    private final VoucherHistoryRepository historyRepository;
    private final VoucherAttachmentRepository attachmentRepository;
    private final VoucherPaymentRepository paymentRepository;
    private final VoucherBankChangeRepository bankChangeRepository;
    private final VoucherClassificationRepository classificationRepository;
    private final VoteLineService voteLineService;

    @Override
    public Voucher createDirect(CreateVoucherCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Voucher payload is required");
        }
        Voucher voucher = buildVoucher(
                command.departmentId(),
                command.dateRequested(),
                command.description(),
                command.initiator(),
                command.category(),
                command.type(),
                command.beneficiary(),
                command.beneficiaryAccount(),
                command.voteCode(),
                command.budgetQuery(),
                command.sourceAccount(),
                command.hasTax(),
                command.voucherAmount(),
                command.contractNo(),
                command.invoiceNo(),
                command.deliveryDate(),
                command.classificationId(),
                null);
        return persistNewVoucher(voucher);
    }

    @Override
    public Voucher createFromOrder(CreateOrderVoucherCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Order voucher payload is required");
        }
        if (command.orderNo() == null) {
            throw new InvalidRequestException("Order number is required");
        }
        Voucher voucher = buildVoucher(
                command.departmentId(),
                command.dateRequested(),
                command.description(),
                command.initiator(),
                ORDER_VOUCHER_CATEGORY,
                command.type(),
                command.beneficiary(),
                command.beneficiaryAccount(),
                command.voteCode(),
                command.budgetQuery(),
                command.sourceAccount(),
                command.hasTax(),
                command.voucherAmount(),
                command.contractNo(),
                command.invoiceNo(),
                command.deliveryDate(),
                command.classificationId(),
                command.orderNo());
        return persistNewVoucher(voucher);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Voucher> list(Pageable pageable, String status, String search) {
        Specification<Voucher> specification = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.isFalse(root.get("deleted")));
            if (StringUtils.hasText(status)) {
                predicates.add(criteriaBuilder.equal(
                        criteriaBuilder.upper(root.get("status")),
                        status.trim().toUpperCase(Locale.ROOT)));
            }
            if (StringUtils.hasText(search)) {
                String like = "%" + search.trim().toLowerCase(Locale.ROOT) + "%";
                predicates.add(criteriaBuilder.or(
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("voucherNumber")), like),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("description")), like),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("beneficiary")), like),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("initiator")), like),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("voteCode")), like),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("contractNo")), like),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("invoiceNo")), like)));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        return voucherRepository.findAll(specification, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Voucher get(Long id) {
        return requireVoucher(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VoucherHistory> history(Long id) {
        requireVoucher(id);
        return historyRepository.findByVoucherIdOrderByIdAsc(id);
    }

    @Override
    public Voucher approve(Long id, String approver, String comment) {
        Voucher voucher = requireVoucher(id);
        if (!STATUS_PENDING.equals(voucher.getStatus())) {
            throw new InvalidRequestException("Voucher " + id + " is not PENDING (status: "
                    + voucher.getStatus() + ")");
        }
        String cleanApprover = requireText(approver, "Approver is required");
        VoucherStage currentStage = voucher.getStage();
        if (currentStage == null) {
            throw new InvalidRequestException("Voucher " + id + " has no approval stage");
        }

        int currentPriority = priorityOf(currentStage);
        VoucherStage nextStage = stageRepository.findByDeletedFalseOrderByPriorityAsc().stream()
                .filter(stage -> priorityOf(stage) > currentPriority)
                .min(Comparator.comparingInt(stage -> priorityOf(stage)))
                .orElse(null);

        if (nextStage == null) {
            voucher.setStatus(STATUS_APPROVED);
        } else {
            voucher.setStage(nextStage);
        }
        voucherRepository.save(voucher);
        recordHistory(voucher, currentStage, cleanApprover, LocalDate.now(),
                trimToNull(comment), OUTCOME_APPROVED);
        return voucher;
    }

    @Override
    public Voucher reject(Long id, String approver, String comment) {
        Voucher voucher = requireVoucher(id);
        if (!STATUS_PENDING.equals(voucher.getStatus())) {
            throw new InvalidRequestException("Voucher " + id + " is not PENDING (status: "
                    + voucher.getStatus() + ")");
        }
        String cleanApprover = requireText(approver, "Approver is required");
        voucher.setStatus(STATUS_REJECTED);
        voucherRepository.save(voucher);
        voteLineService.reverseEntries(VOTE_SOURCE_VOUCHER, String.valueOf(id));
        recordHistory(voucher, voucher.getStage(), cleanApprover, LocalDate.now(),
                trimToNull(comment), OUTCOME_REJECTED);
        return voucher;
    }

    @Override
    public Voucher pay(Long id, PayVoucherCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Payment payload is required");
        }
        Voucher voucher = requireVoucher(id);
        if (!STATUS_APPROVED.equals(voucher.getStatus())) {
            throw new InvalidRequestException("Only APPROVED vouchers can be paid");
        }
        BigDecimal amount = command.amount() == null ? voucher.getVoucherAmount() : command.amount();
        if (amount == null || amount.signum() <= 0) {
            throw new InvalidRequestException("Payment amount is required and must be greater than zero");
        }
        LocalDate paymentDate = command.paymentDate() == null ? LocalDate.now() : command.paymentDate();
        String prefix = "PV-" + paymentDate.getYear() + "-";
        long nextSequence = voucherRepository.countByVoucherNumberStartingWith(prefix) + 1;
        voucher.setVoucherNumber(prefix + String.format("%04d", nextSequence));
        voucher.setStatus(STATUS_PAID);
        voucherRepository.save(voucher);
        voteLineService.markPosted(VOTE_SOURCE_VOUCHER, String.valueOf(id));

        VoucherPayment payment = new VoucherPayment();
        payment.setVoucher(voucher);
        payment.setAmount(amount);
        payment.setPaymentDate(paymentDate);
        payment.setSourceAccount(StringUtils.hasText(command.sourceAccount())
                ? command.sourceAccount().trim() : voucher.getSourceAccount());
        payment.setReference(trimToNull(command.reference()));
        payment.setPaidBy(trimToNull(command.paidBy()));
        payment.setActive(true);
        payment.setDeleted(false);
        paymentRepository.save(payment);

        recordHistory(voucher, voucher.getStage(), payment.getPaidBy(), paymentDate,
                "Payment " + voucher.getVoucherNumber(), OUTCOME_PAID);
        return voucher;
    }

    @Override
    public Voucher reverse(Long id, String actor) {
        Voucher voucher = requireVoucher(id);
        if (!STATUS_APPROVED.equals(voucher.getStatus())) {
            throw new InvalidRequestException("Only APPROVED vouchers can be reversed");
        }
        String cleanActor = requireText(actor, "Actor is required");
        voucher.setStatus(STATUS_REVERSED);
        voucher.setReversed(YES);
        voucherRepository.save(voucher);
        voteLineService.reverseEntries(VOTE_SOURCE_VOUCHER, String.valueOf(id));
        recordHistory(voucher, voucher.getStage(), cleanActor, LocalDate.now(),
                "Voucher reversed", OUTCOME_REVERSED);
        return voucher;
    }

    @Override
    public VoucherAttachment addAttachment(Long voucherId, AddVoucherAttachmentCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Attachment payload is required");
        }
        Voucher voucher = requireVoucher(voucherId);
        VoucherAttachment attachment = new VoucherAttachment();
        attachment.setVoucher(voucher);
        attachment.setAttachmentType(trimToNull(command.attachmentType()));
        attachment.setPath(requireText(command.path(), "Attachment path is required"));
        attachment.setNotes(trimToNull(command.notes()));
        attachment.setActive(true);
        attachment.setDeleted(false);
        return attachmentRepository.save(attachment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VoucherAttachment> listAttachments(Long voucherId) {
        requireVoucher(voucherId);
        return attachmentRepository.findByVoucherIdOrderByIdDesc(voucherId);
    }

    @Override
    public VoucherBankChange requestBankChange(Long voucherId, RequestVoucherBankChangeCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Bank change payload is required");
        }
        Voucher voucher = requireVoucher(voucherId);
        VoucherBankChange change = new VoucherBankChange();
        change.setVoucher(voucher);
        change.setOldAccount(StringUtils.hasText(command.oldAccount())
                ? command.oldAccount().trim() : voucher.getSourceAccount());
        change.setNewAccount(requireText(command.newAccount(), "New account is required"));
        change.setRequestedBy(trimToNull(command.requestedBy()));
        change.setStatus(STATUS_PENDING);
        change.setNotes(trimToNull(command.notes()));
        change.setActive(true);
        change.setDeleted(false);
        return bankChangeRepository.save(change);
    }

    @Override
    public VoucherBankChange approveBankChange(Long changeId, String approvedBy) {
        VoucherBankChange change = requireBankChange(changeId);
        if (!STATUS_PENDING.equals(change.getStatus())) {
            throw new InvalidRequestException("Bank change " + changeId + " is not PENDING");
        }
        Voucher voucher = change.getVoucher();
        if (voucher == null || voucher.isDeleted()) {
            throw new RecordNotFoundException("Voucher not found for bank change: " + changeId);
        }
        change.setStatus(STATUS_APPROVED);
        change.setApprovedBy(trimToNull(approvedBy));
        voucher.setSourceAccount(change.getNewAccount());
        voucherRepository.save(voucher);
        return bankChangeRepository.save(change);
    }

    @Override
    public VoucherBankChange rejectBankChange(Long changeId, String approvedBy) {
        VoucherBankChange change = requireBankChange(changeId);
        if (!STATUS_PENDING.equals(change.getStatus())) {
            throw new InvalidRequestException("Bank change " + changeId + " is not PENDING");
        }
        change.setStatus(STATUS_REJECTED);
        change.setApprovedBy(trimToNull(approvedBy));
        return bankChangeRepository.save(change);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VoucherClassification> listClassifications(String status) {
        if (StringUtils.hasText(status)) {
            return classificationRepository.findByStatusIgnoreCaseAndDeletedFalseOrderByTitleAsc(status.trim());
        }
        return classificationRepository.findByDeletedFalseOrderByTitleAsc();
    }

    @Override
    public VoucherClassification createClassification(CreateVoucherClassificationCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Classification payload is required");
        }
        String title = requireText(command.title(), "Classification title is required");
        if (classificationRepository.existsByTitleIgnoreCaseAndDeletedFalse(title)) {
            throw new InvalidRequestException("A classification titled " + title + " already exists");
        }
        VoucherClassification classification = new VoucherClassification();
        classification.setTitle(title);
        classification.setStatus(normalizeStatus(command.status()));
        classification.setActive(true);
        classification.setDeleted(false);
        return classificationRepository.save(classification);
    }

    @Override
    public VoucherClassification updateClassification(Long id, UpdateVoucherClassificationCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Classification payload is required");
        }
        VoucherClassification classification = requireClassification(id);
        if (command.title() != null) {
            String title = requireText(command.title(), "Classification title is required");
            if (!title.equalsIgnoreCase(classification.getTitle())) {
                classificationRepository.findByTitleIgnoreCaseAndDeletedFalse(title)
                        .filter(existing -> !existing.getId().equals(id))
                        .ifPresent(existing -> {
                            throw new InvalidRequestException(
                                    "A classification titled " + title + " already exists");
                        });
            }
            classification.setTitle(title);
        }
        if (command.status() != null) {
            classification.setStatus(normalizeStatus(command.status()));
        }
        return classificationRepository.save(classification);
    }

    @Override
    public void deleteClassification(Long id) {
        VoucherClassification classification = requireClassification(id);
        classification.setDeleted(true);
        classification.setActive(false);
        classificationRepository.save(classification);
    }

    @Override
    @Transactional(readOnly = true)
    public VoucherDashboard dashboard() {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (String status : List.of(STATUS_PENDING, STATUS_APPROVED, STATUS_REJECTED,
                STATUS_PAID, STATUS_REVERSED)) {
            counts.put(status, voucherRepository.countByStatusAndDeletedFalse(status));
        }
        BigDecimal totalPaid = paymentRepository.sumPayments();
        if (totalPaid == null) {
            totalPaid = BigDecimal.ZERO;
        }
        return new VoucherDashboard(counts, voucherRepository.countByDeletedFalse(), totalPaid);
    }

    private Voucher buildVoucher(Long departmentId,
                                 LocalDate dateRequested,
                                 String description,
                                 String initiator,
                                 String category,
                                 String type,
                                 String beneficiary,
                                 String beneficiaryAccount,
                                 String voteCode,
                                 String budgetQuery,
                                 String sourceAccount,
                                 String hasTax,
                                 BigDecimal voucherAmount,
                                 String contractNo,
                                 String invoiceNo,
                                 LocalDate deliveryDate,
                                 Long classificationId,
                                 Long orderNo) {
        if (voucherAmount != null && voucherAmount.signum() < 0) {
            throw new InvalidRequestException("Voucher amount cannot be negative");
        }
        Voucher voucher = new Voucher();
        voucher.setDepartmentId(departmentId);
        voucher.setDateRequested(dateRequested == null ? LocalDate.now() : dateRequested);
        voucher.setDescription(trimToNull(description));
        voucher.setInitiator(trimToNull(initiator));
        voucher.setCategory(trimToNull(category));
        voucher.setStage(resolveFirstStage());
        voucher.setType(trimToNull(type));
        voucher.setStatus(STATUS_PENDING);
        voucher.setBeneficiary(trimToNull(beneficiary));
        voucher.setBeneficiaryAccount(trimToNull(beneficiaryAccount));
        voucher.setVoteCode(trimToNull(voteCode));
        voucher.setBudgetQuery(trimToNull(budgetQuery));
        voucher.setSourceAccount(trimToNull(sourceAccount));
        voucher.setHasTax(trimToNull(hasTax));
        voucher.setVoucherAmount(voucherAmount);
        voucher.setOrderNo(orderNo);
        voucher.setContractNo(trimToNull(contractNo));
        voucher.setInvoiceNo(trimToNull(invoiceNo));
        voucher.setDeliveryDate(deliveryDate);
        voucher.setVoucherNumber(null);
        voucher.setDemoted(NO);
        voucher.setReversed(NO);
        voucher.setClassification(resolveClassification(classificationId));
        voucher.setActive(true);
        voucher.setDeleted(false);
        return voucher;
    }

    private Voucher persistNewVoucher(Voucher voucher) {
        VoteLine voteLine = resolveVoteLine(voucher);
        Voucher saved = voucherRepository.save(voucher);
        if (voteLine != null && saved.getVoucherAmount() != null
                && saved.getVoucherAmount().signum() > 0) {
            voteLineService.recordDebit(voteLine, saved.getVoucherAmount(),
                    VOTE_SOURCE_VOUCHER, String.valueOf(saved.getId()), VOTE_LEDGER_PENDING,
                    "Voucher #" + saved.getId()
                            + (StringUtils.hasText(saved.getDescription())
                            ? " - " + saved.getDescription() : ""),
                    saved.getDateRequested());
        }
        recordHistory(saved, saved.getStage(), saved.getInitiator(), LocalDate.now(),
                "Voucher initialized", OUTCOME_INITIALIZED);
        return saved;
    }

    private VoteLine resolveVoteLine(Voucher voucher) {
        if (!StringUtils.hasText(voucher.getVoteCode())) {
            return null;
        }
        VoteLine voteLine = voteLineService.requireActiveByCode(voucher.getVoteCode());
        BigDecimal amount = voucher.getVoucherAmount();
        if (amount != null && amount.signum() > 0) {
            BigDecimal available = voteLineService.availableBalance(voteLine.getId());
            if (available.compareTo(amount) < 0) {
                throw new InvalidRequestException("Voucher amount " + amount.toPlainString()
                        + " exceeds available balance " + available.toPlainString()
                        + " on vote line " + voteLine.getVoteCode());
            }
        }
        return voteLine;
    }

    private VoucherStage resolveFirstStage() {
        return stageRepository.findFirstByDeletedFalseOrderByPriorityAscIdAsc()
                .orElseThrow(() -> new InvalidRequestException("No voucher approval stages configured"));
    }

    private VoucherClassification resolveClassification(Long classificationId) {
        if (classificationId == null) {
            return null;
        }
        VoucherClassification classification = classificationRepository.findById(classificationId)
                .orElseThrow(() -> new RecordNotFoundException(
                        "Voucher classification not found: " + classificationId));
        if (classification.isDeleted()) {
            throw new RecordNotFoundException("Voucher classification not found: " + classificationId);
        }
        return classification;
    }

    private Voucher requireVoucher(Long id) {
        if (id == null) {
            throw new InvalidRequestException("Voucher id is required");
        }
        Voucher voucher = voucherRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Voucher not found: " + id));
        if (voucher.isDeleted()) {
            throw new RecordNotFoundException("Voucher not found: " + id);
        }
        return voucher;
    }

    private VoucherBankChange requireBankChange(Long id) {
        if (id == null) {
            throw new InvalidRequestException("Bank change id is required");
        }
        VoucherBankChange change = bankChangeRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Voucher bank change not found: " + id));
        if (change.isDeleted()) {
            throw new RecordNotFoundException("Voucher bank change not found: " + id);
        }
        return change;
    }

    private VoucherClassification requireClassification(Long id) {
        if (id == null) {
            throw new InvalidRequestException("Classification id is required");
        }
        VoucherClassification classification = classificationRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Voucher classification not found: " + id));
        if (classification.isDeleted()) {
            throw new RecordNotFoundException("Voucher classification not found: " + id);
        }
        return classification;
    }

    private void recordHistory(Voucher voucher, VoucherStage stage, String approver,
                               LocalDate actionDate, String comment, ApprovalStatus outcome) {
        VoucherHistory history = new VoucherHistory();
        history.setVoucher(voucher);
        history.setApprover(trimToNull(approver));
        history.setStageId(stage == null ? null : stage.getId());
        history.setActionDate(actionDate);
        history.setComment(comment);
        history.setOutcome(outcome);
        history.setActive(true);
        history.setDeleted(false);
        historyRepository.save(history);
    }

    private int priorityOf(VoucherStage stage) {
        return stage.getPriority() == null ? 0 : stage.getPriority();
    }

    private String normalizeStatus(String status) {
        return StringUtils.hasText(status) ? status.trim().toUpperCase(Locale.ROOT) : STATUS_ACTIVE;
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new InvalidRequestException(message);
        }
        return value.trim();
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
