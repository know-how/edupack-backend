package com.edupack.EmployeeEngagement.context.Seeders;

import com.edupack.EmployeeEngagement.context.Models.HumanResourceEngagementAnswerCategory;
import com.edupack.EmployeeEngagement.context.Models.HumanResourceEngagementAnswerCategoryOption;
import com.edupack.EmployeeEngagement.context.Models.HumanResourceEngagementSection;
import com.edupack.EmployeeEngagement.context.Repositories.HumanResourceEngagementAnswerCategoryRepository;
import com.edupack.EmployeeEngagement.context.Repositories.HumanResourceEngagementSectionRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.EmployeeEngagement.Seeders
 * @DATE : 09/20/2025-23:34
 */

@AllArgsConstructor
@Configuration
@Slf4j
public class EngagementSeeder implements InitializingBean {
    private final HumanResourceEngagementAnswerCategoryRepository answerCategoryRepository;
    private final HumanResourceEngagementSectionRepository humanResourceEngagementSectionRepository;


    @Override
    public void afterPropertiesSet() throws Exception {
        // Check if data already exists to prevent re-seeding
        if (answerCategoryRepository.count() > 0) {
            System.out.println("Database already seeded. Skipping seeder.");
            return;
        }

        System.out.println("Seeding database with initial data...");
        List<String> sectionNames = List.of(
                "Demographics",
                "Employee Engagement and Job Satisfaction",
                "Health, Safety and Wellness",
                "Compensation and Benefits",
                "Career Growth and Development",
                "Leadership and Communication",
                "Organizational Culture",
                "Future with ZETDC",
                "Suggestions for Improvement"
        );

        List<Map<String, Object>> categoriesData = List.of(
                Map.of("category", "Agree - Disagree", "options", List.of(
                        Map.of("option", "Strongly agree", "weight", 2),
                        Map.of("option", "Agree", "weight", 1),
                        Map.of("option", "Neutral", "weight", 0),
                        Map.of("option", "Disagree", "weight", -1),
                        Map.of("option", "Strongly disagree", "weight", -2)
                )),
                Map.of("category", "Satisfied - Dissatisfied", "options", List.of(
                        Map.of("option", "Very Satisfied", "weight", 2),
                        Map.of("option", "Satisfied", "weight", 1),
                        Map.of("option", "Neutral", "weight", 0),
                        Map.of("option", "Dissatisfied", "weight", -1),
                        Map.of("option", "Very Dissatisfied", "weight", -2)
                )),
                Map.of("category", "Yes -Neutral - No", "options", List.of(
                        Map.of("option", "Yes", "weight", 1),
                        Map.of("option", "Neutral", "weight", 0),
                        Map.of("option", "No", "weight", -1)
                )),
                Map.of("category", "Effective - Not effective", "options", List.of(
                        Map.of("option", "Very Effectively", "weight", 2),
                        Map.of("option", "Effectively", "weight", 1),
                        Map.of("option", "Neutral", "weight", 0),
                        Map.of("option", "Ineffectively", "weight", -1),
                        Map.of("option", "Very Ineffectively", "weight", 1)
                )),
                Map.of("category", "Age", "options", List.of(
                        Map.of("option", "30 and Below", "weight", 0),
                        Map.of("option", "31-40", "weight", 0),
                        Map.of("option", "41-50", "weight", 0),
                        Map.of("option", "51-65", "weight", 0),
                        Map.of("option", "65+", "weight", 0)
                )),
                Map.of("category", "Gender", "options", List.of(
                        Map.of("option", "Male", "weight", 0),
                        Map.of("option", "Female", "weight", 0)
                )),
                Map.of("category", "Education", "options", List.of(
                        Map.of("option", "Secondary Level", "weight", 0),
                        Map.of("option", "Certificate Level", "weight", 0),
                        Map.of("option", "Diploma Level", "weight", 0),
                        Map.of("option", "Undergraduate", "weight", 0),
                        Map.of("option", "Postgraduate", "weight", 0),
                        Map.of("option", "PhD", "weight", 0),
                        Map.of("option", "Other", "weight", 0)
                )),
                Map.of("category", "Job Category", "options", List.of(
                        Map.of("option", "General Worker (A1-A3)", "weight", 0),
                        Map.of("option", "Semi-skilled (B1-B5)", "weight", 0),
                        Map.of("option", "Skilled / Junior Supervisory (C1-C3)", "weight", 0),
                        Map.of("option", "Professional Supervisory (C4-D2)", "weight", 0),
                        Map.of("option", "Middle Management (D3-D4)", "weight", 0),
                        Map.of("option", "Senior Management (D5 and above)", "weight", 0)
                )),
                Map.of("category", "Employment Type", "options", List.of(
                        Map.of("option", "Permanent", "weight", 0),
                        Map.of("option", "Fixed Term Contract", "weight", 0),
                        Map.of("option", "Post Graduate Trainee", "weight", 0),
                        Map.of("option", "Apprentice", "weight", 0)
                )),
                Map.of("category", "Department", "options", List.of(
                        Map.of("option", "Engineering", "weight", 0),
                        Map.of("option", "Commercial", "weight", 0),
                        Map.of("option", "Procurement", "weight", 0),
                        Map.of("option", "Finance", "weight", 0),
                        Map.of("option", "Human Resource & Admin", "weight", 0),
                        Map.of("option", "IT", "weight", 0),
                        Map.of("option", "Risk Management", "weight", 0),
                        Map.of("option", "Legal", "weight", 0)
                )),
                Map.of("category", "Engagement Service", "options", List.of(
                        Map.of("option", "5 years and below", "weight", 0),
                        Map.of("option", "6 - 10 years", "weight", 0),
                        Map.of("option", "11 - 16 years", "weight", 0),
                        Map.of("option", "17 - 20 years", "weight", 0),
                        Map.of("option", "21 years & above", "weight", 0)
                )),
                Map.of("category", "Regions", "options", List.of(
                        Map.of("option", "Harare Region", "weight", 0),
                        Map.of("option", "Southern Region", "weight", 0),
                        Map.of("option", "Northern Region", "weight", 0),
                        Map.of("option", "Western Region", "weight", 0),
                        Map.of("option", "Eastern Region", "weight", 0),
                        Map.of("option", "Transmission East", "weight", 0),
                        Map.of("option", "Distribution Head Office", "weight", 0),
                        Map.of("option", "Transmission Head Office", "weight", 0),
                        Map.of("option", "Transmission West", "weight", 0)
                )),
                Map.of("category", "Engagement", "options", List.of(
                        Map.of("option", "Very engaged", "weight", 2),
                        Map.of("option", "Engaged", "weight", 1),
                        Map.of("option", "Neutral", "weight", 0),
                        Map.of("option", "Disengaged", "weight", -1),
                        Map.of("option", "Very disengaged", "weight", -2)
                )),
                Map.of("category", "Rating", "options", List.of(
                        Map.of("option", "Excellent", "weight", 2),
                        Map.of("option", "Good", "weight", 1),
                        Map.of("option", "Fair", "weight", 0),
                        Map.of("option", "Poor", "weight", -1),
                        Map.of("option", "Very Poor", "weight", -2)
                )),
                Map.of("category", "Compansation", "options", List.of(
                        Map.of("option", "Better compensation and benefit", "weight", 0),
                        Map.of("option", "Improved work-life balance", "weight", 0),
                        Map.of("option", "More career development opportunities", "weight", 0),
                        Map.of("option", "Better leadership/management", "weight", 0),
                        Map.of("option", "Improved organizational culture", "weight", 0),
                        Map.of("option", "Other (please specify):", "weight", 0)
                )),
                Map.of("category", "Yes - No", "options", List.of(
                        Map.of("option", "yes", "weight", 1),
                        Map.of("option", "no", "weight", -1)
                )),
                Map.of("category", "Always", "options", List.of(
                        Map.of("option", "Always", "weight", 2),
                        Map.of("option", "Often", "weight", 1),
                        Map.of("option", "Sometimes", "weight", 0),
                        Map.of("option", "Rarely", "weight", -1),
                        Map.of("option", "Never", "weight", -2)
                )),
                Map.of("category", "Important", "options", List.of(
                        Map.of("option", "Very important", "weight", 2),
                        Map.of("option", "Important", "weight", 1),
                        Map.of("option", "Some what important", "weight", 0),
                        Map.of("option", "Not very important", "weight", -1),
                        Map.of("option", "Not important at all", "weight", -2)
                )),
                Map.of("category", "Daily 6 options", "options", List.of(
                        Map.of("option", "Daily", "weight", 2),
                        Map.of("option", "Several Times A Week", "weight", 1),
                        Map.of("option", "A Few Times A Week", "weight", 0),
                        Map.of("option", "Once A Week", "weight", -1),
                        Map.of("option", "Less Than Once A Week", "weight", -2),
                        Map.of("option", "Never", "weight", -2)
                )),
                Map.of("category", "Daily 5 options", "options", List.of(
                        Map.of("option", "Daily", "weight", 2),
                        Map.of("option", "Several Times A Week", "weight", 1),
                        Map.of("option", "A Few Times A Week", "weight", 0),
                        Map.of("option", "Rarely", "weight", -1),
                        Map.of("option", "Never", "weight", -2)
                )),
                Map.of("category", "Input No Options", "options", List.of())
        );

        if (answerCategoryRepository.count() == 0) {
            for (Map<String, Object> categoryData : categoriesData) {
                String categoryName = (String) categoryData.get("category");
                List<Map<String, Object>> optionsData = (List<Map<String, Object>>) categoryData.get("options");

                HumanResourceEngagementAnswerCategory category = new HumanResourceEngagementAnswerCategory();
                category.setCategory(categoryName);
                List<HumanResourceEngagementAnswerCategoryOption> options = new ArrayList<>();

                for (Map<String, Object> optionData : optionsData) {
                    HumanResourceEngagementAnswerCategoryOption option = new HumanResourceEngagementAnswerCategoryOption();
                    option.setOption((String) optionData.get("option"));
                    option.setWeight((int) optionData.get("weight"));
                    option.setCategory(category);
                    options.add(option);
                }

                category.setOptions(options);
                answerCategoryRepository.save(category);
            }
        }


        System.out.println("Database seeding answe categories complete.");

        System.out.println("Database seeding sections.");

        if (humanResourceEngagementSectionRepository.count() == 0) {
            sectionNames.forEach(name -> {
                HumanResourceEngagementSection section = new HumanResourceEngagementSection();
                section.setName(name);
                humanResourceEngagementSectionRepository.save(section);
            });
        }

        System.out.println("Database seeding sections complete.");
    }
}
