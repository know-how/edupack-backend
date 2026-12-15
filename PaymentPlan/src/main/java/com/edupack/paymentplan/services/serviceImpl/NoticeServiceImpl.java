package com.edupack.paymentplan.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.paymentplan.Model.PaymentPlan;
import com.edupack.paymentplan.Model.PaymentPlanAction;
import com.edupack.paymentplan.Model.PaymentPlanConfig;
import com.edupack.paymentplan.Model.PaymentPlanNotice;
import com.edupack.paymentplan.Repositories.ActionRepository;
import com.edupack.paymentplan.Repositories.ConfigRepository;
import com.edupack.paymentplan.Repositories.NoticeRepository;
import com.edupack.paymentplan.Repositories.PaymentPlanRepository;
import com.edupack.paymentplan.services.NoticeService;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class NoticeServiceImpl implements NoticeService {

    private static final String PLAN_STATUS_PENDING = "PENDING";
    private static final int DEFAULT_FIRST_NOTICE_DAYS = 7;
    private static final int DEFAULT_SECOND_NOTICE_DAYS = 14;
    private static final int DEFAULT_SUMMON_DAYS = 30;

    private final PaymentPlanRepository paymentPlanRepository;
    private final NoticeRepository noticeRepository;
    private final ConfigRepository configRepository;
    private final ActionRepository actionRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<PaymentPlan> defaulters(Pageable pageable) {
        LocalDate today = LocalDate.now();
        Specification<PaymentPlan> specification = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.isFalse(root.get("deleted")));
            predicates.add(criteriaBuilder.equal(root.get("planStatus"), PLAN_STATUS_PENDING));
            predicates.add(criteriaBuilder.lessThan(root.get("endDate"), today));
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        return paymentPlanRepository.findAll(specification, pageable);
    }

    @Override
    public List<PaymentPlanNotice> createNotices(int level) {
        if (level < 1 || level > 3) {
            throw new InvalidRequestException("Notice level must be 1, 2 or 3");
        }
        PaymentPlanConfig config = configRepository.findFirstByOrderByIdAsc().orElse(null);
        LocalDate today = LocalDate.now();
        List<PaymentPlan> plans = paymentPlanRepository
                .findByPlanStatusAndEndDateBeforeOrderByIdAsc(PLAN_STATUS_PENDING, today);
        List<PaymentPlanNotice> created = new ArrayList<>();

        for (PaymentPlan plan : plans) {
            if (plan.isDeleted()) {
                continue;
            }
            if (noticeRepository.existsByPlanIdAndNoticeNumber(plan.getId(), level)) {
                continue;
            }
            if (level == 2 && !previousNoticeExpired(plan.getId(), 1, today)) {
                continue;
            }
            if (level == 3 && !previousNoticeExpired(plan.getId(), 2, today)) {
                continue;
            }
            PaymentPlanNotice notice = new PaymentPlanNotice();
            notice.setPlan(plan);
            notice.setNoticeNumber(level);
            notice.setNoticeInitiator("System");
            notice.setStartDate(today);
            notice.setEndDate(today.plusDays(resolveDays(config, level)));
            notice.setActive(true);
            notice.setDeleted(false);
            created.add(noticeRepository.save(notice));
            recordAction(plan, actionForLevel(level), "Notice level " + level + " issued");
        }
        return created;
    }

    private boolean previousNoticeExpired(Long planId, int previousLevel, LocalDate today) {
        return noticeRepository.findByPlanIdAndNoticeNumber(planId, previousLevel)
                .map(notice -> notice.getEndDate() != null && notice.getEndDate().isBefore(today))
                .orElse(false);
    }

    private long resolveDays(PaymentPlanConfig config, int level) {
        Integer configured = null;
        if (config != null) {
            configured = switch (level) {
                case 1 -> config.getFirstNoticeDays();
                case 2 -> config.getSecondNoticeDays();
                default -> config.getSummonDays();
            };
        }
        if (configured != null && configured >= 0) {
            return configured;
        }
        return switch (level) {
            case 1 -> DEFAULT_FIRST_NOTICE_DAYS;
            case 2 -> DEFAULT_SECOND_NOTICE_DAYS;
            default -> DEFAULT_SUMMON_DAYS;
        };
    }

    private String actionForLevel(int level) {
        return switch (level) {
            case 1 -> "First notice";
            case 2 -> "Second notice";
            default -> "Summon";
        };
    }

    private void recordAction(PaymentPlan plan, String action, String notes) {
        PaymentPlanAction entry = new PaymentPlanAction();
        entry.setPlan(plan);
        entry.setActionDate(LocalDate.now());
        entry.setAction(action);
        entry.setNotes(StringUtils.hasText(notes) ? notes.trim() : null);
        entry.setActive(true);
        entry.setDeleted(false);
        actionRepository.save(entry);
    }
}
