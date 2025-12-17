package com.edupack.Recruitment.context.services;

import com.edupack.Recruitment.context.Models.RecruitmentApplicantDetail;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Random;

@Service
public class AIInterviewService {

    /**
     * Scores an applicant based on their skills and resume content.
     * In a real implementation, this would call an external AI API (e.g., OpenAI).
     *
     * @param applicant The applicant to score.
     * @return A score between 0.0 and 100.0.
     */
    public Double scoreApplicant(RecruitmentApplicantDetail applicant) {
        // Placeholder logic: Random score for demonstration + boost for having skills
        double baseScore = 50.0;
        if (applicant.getSkills() != null && !applicant.getSkills().isEmpty()) {
            baseScore += applicant.getSkills().size() * 5.0;
        }

        // Simulating AI analysis variability
        Random random = new Random();
        double aiAdjustment = random.nextDouble() * 20.0;

        return Math.min(100.0, baseScore + aiAdjustment);
    }

    /**
     * Suggests interview times based on applicant and interviewer availability.
     *
     * @param applicant The applicant.
     * @return A list of suggested time slots (strings for now).
     */
    public List<String> suggestInterviewSlots(RecruitmentApplicantDetail applicant) {
        // Placeholder logic
        return List.of("2025-12-20 10:00", "2025-12-21 14:00", "2025-12-22 09:00");
    }
}
