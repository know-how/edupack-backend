package com.edupack.EmployeeEngagement.context.services;

import com.edupack.EmployeeEngagement.context.Models.HumanResourceEngagementSurvey;
import com.edupack.EmployeeEngagement.context.OpenAi.DTO.AiAnalysisDto;
import com.edupack.EmployeeEngagement.context.OpenAi.OpenAiService;
import com.edupack.EmployeeEngagement.context.Repositories.HumanResourceEngagementSurveyRepository;
import com.edupack.EmployeeEngagement.context.Repositories.HumanResourceEngagementSurveyResponseAnswerRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.EmployeeEngagement.context.services
 * @DATE : 09/21/2025-00:57
 */
@Service
@RequiredArgsConstructor
public class SurveyAnalysisService {

//    private final HumanResourceEngagementSurveyRepository surveyRepository;
//    private final HumanResourceEngagementSurveyResponseAnswerRepository surveyResponseAnswerRepository;
//    private final OpenAiService openAiService; // Identical to the first response
//
//    @Transactional
//    public AnalysisResult analyzeSurvey(Long surveyId) {
//        HumanResourceEngagementSurvey survey = surveyRepository.findById(surveyId)
//                .orElseThrow(() -> new RuntimeException("Survey not found"));
//
//        // 1. Gather all open-ended answers for this survey using our custom query
//        List<String> openEndedFeedback = surveyResponseAnswerRepository.findOpenEndedAnswersBySurveyId(surveyId);
//
//        if (openEndedFeedback.isEmpty()) {
//            throw new RuntimeException("No open-ended feedback available to analyze.");
//        }
//
//        // 2. Call the AI service
//        // .block() is used for simplicity. In a production system, you'd handle the reactive Mono stream.
//        AiAnalysisDto analysisDto = openAiService.getAnalysis(openEndedFeedback).block();
//
//        if (analysisDto == null) {
//            throw new RuntimeException("AI analysis returned no result.");
//        }
//
//        // 3. Create and save the AnalysisResult entity
//        AiAnalysisDto analysisResult = new AiAnalysisDto();
//        analysisResult.setOverallSentiment(analysisDto.getOverallSentiment());
//        analysisResult.setSentimentScore(analysisDto.getSentimentScore());
//        analysisResult.setSummary(analysisDto.getSummary());
//        analysisResult.setRecommendations(analysisDto.getRecommendations());
//        analysisResult.setSurvey(survey);
//
//        survey.setAnalysisResult(analysisResult);
//        surveyRepository.save(survey);
//
//        return analysisResult;
//    }
}
