package com.edupack.admission.services.serviceImpl;

import com.edupack.admission.Models.AdmissionStageHistory;
import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.admission.Models.Enums.ApplictionProgress;
import com.edupack.admission.Repositories.AdmissionStageHistoryRepository;
import com.edupack.admission.Repositories.AdmissionStudentRepository;
import com.edupack.admission.services.AdmissionDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdmissionDashboardServiceImpl implements AdmissionDashboardService {

    private static final int ACTIVITY_LIMIT = 10;

    private final AdmissionStudentRepository admissionStudentRepository;
    private final AdmissionStageHistoryRepository stageHistoryRepository;

    @Override
    public DashboardMetrics metrics() {
        long totalApplicants = admissionStudentRepository.countActive();

        long underReview = admissionStudentRepository.countActiveByStatusIn(
                List.of(ApplictionProgress.Processing, ApplictionProgress.OnHold));

        long interviewsScheduled = stageHistoryRepository.countDistinctStudentsAtStageNamed("interview");

        long offersSent = admissionStudentRepository.countActiveByStatusIn(List.of(ApplictionProgress.Accepted));

        return new DashboardMetrics(totalApplicants, underReview, interviewsScheduled, offersSent);
    }

    @Override
    public List<FunnelStage> funnel() {
        long total = admissionStudentRepository.countActive();
        if (total == 0) {
            return List.of();
        }

        Map<ApplictionProgress, Long> counts = admissionStudentRepository.countGroupedByStatus().stream()
                .collect(Collectors.toMap(
                        row -> (ApplictionProgress) row[0],
                        row -> (Long) row[1]));

        // Stable, pipeline-order output regardless of DB ordering.
        return List.of(
                ApplictionProgress.NewApplicant,
                ApplictionProgress.Processing,
                ApplictionProgress.Accepted,
                ApplictionProgress.OnHold,
                ApplictionProgress.Returned,
                ApplictionProgress.Rejected)
                .stream()
                .filter(counts::containsKey)
                .map(status -> new FunnelStage(
                        status.name(),
                        counts.get(status),
                        Math.round(counts.get(status) * 100.0 / total)))
                .collect(Collectors.toList());
    }

    @Override
    public List<ActivityItem> activity() {
        return stageHistoryRepository.findLatest(PageRequest.of(0, ACTIVITY_LIMIT)).stream()
                .map(history -> new ActivityItem(
                        fullName(history),
                        action(history),
                        timeAgo(history.getLastModifiedDate() != null
                                ? history.getLastModifiedDate()
                                : history.getCreatedDate())))
                .collect(Collectors.toList());
    }

    @Override
    public List<TrendPoint> trend() {
        Map<YearMonth, Long> counts = new HashMap<>();
        for (AdmissionStudent student : admissionStudentRepository.findByDeletedIsFalseOrderByIdDesc()) {
            LocalDate applied = student.getApplicationDate();
            if (applied == null) {
                continue;
            }
            counts.merge(YearMonth.from(applied), 1L, Long::sum);
        }
        YearMonth end = counts.keySet().stream()
                .max(YearMonth::compareTo)
                .orElse(YearMonth.now());
        DateTimeFormatter labelFormat = DateTimeFormatter.ofPattern("MMM yy", Locale.ENGLISH);
        List<TrendPoint> points = new ArrayList<>();
        for (int offset = 5; offset >= 0; offset--) {
            YearMonth month = end.minusMonths(offset);
            points.add(new TrendPoint(month.format(labelFormat), counts.getOrDefault(month, 0L)));
        }
        return points;
    }

    private String fullName(AdmissionStageHistory history) {
        if (history.getStudent() == null) {
            return "Applicant";
        }
        String first = history.getStudent().getFirstname() == null ? "" : history.getStudent().getFirstname();
        String last = history.getStudent().getLastname() == null ? "" : history.getStudent().getLastname();
        String name = (first + " " + last).trim();
        return name.isEmpty() ? "Applicant" : name;
    }

    private String action(AdmissionStageHistory history) {
        String stage = history.getStage() != null && history.getStage().getName() != null
                ? history.getStage().getName()
                : "Application";
        String outcome = history.getOutcome();
        return outcome == null || outcome.isBlank()
                ? "Moved to " + stage
                : "Moved to " + stage + " (" + outcome + ")";
    }

    private String timeAgo(Date date) {
        if (date == null) {
            return "";
        }
        long diffMs = System.currentTimeMillis() - date.getTime();
        if (diffMs < 0) {
            diffMs = 0;
        }
        long seconds = diffMs / 1000;
        if (seconds < 60) {
            return "just now";
        }
        long minutes = seconds / 60;
        if (minutes < 60) {
            return minutes + " minute" + (minutes == 1 ? "" : "s") + " ago";
        }
        long hours = minutes / 60;
        if (hours < 24) {
            return hours + " hour" + (hours == 1 ? "" : "s") + " ago";
        }
        long days = hours / 24;
        if (days < 7) {
            return days + " day" + (days == 1 ? "" : "s") + " ago";
        }
        long weeks = days / 7;
        if (weeks < 5) {
            return weeks + " week" + (weeks == 1 ? "" : "s") + " ago";
        }
        return new SimpleDateFormat("dd MMM yyyy").format(date);
    }
}
