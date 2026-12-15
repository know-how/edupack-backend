package com.edupack.admission.services;

import java.util.List;

/**
 * Read model behind the admission dashboard — metrics, funnel and recent activity.
 */
public interface AdmissionDashboardService {

    DashboardMetrics metrics();

    List<FunnelStage> funnel();

    List<ActivityItem> activity();

    List<TrendPoint> trend();

    record DashboardMetrics(long totalApplicants, long underReview, long interviewsScheduled, long offersSent) {
    }

    record TrendPoint(String label, long count) {
    }

    record FunnelStage(String stage, long count, long percent) {
    }

    record ActivityItem(String applicantName, String action, String timeAgo) {
    }
}
