package com.edupack.EmployeeEngagement.context.OpenAi;

import com.edupack.EmployeeEngagement.context.OpenAi.DTO.AiAnalysisDto;
import com.edupack.EmployeeEngagement.context.OpenAi.DTO.Message;
import com.edupack.EmployeeEngagement.context.OpenAi.DTO.OpenAiRequest;
import com.edupack.EmployeeEngagement.context.OpenAi.DTO.OpenAiResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.EmployeeEngagement.context.OpenAi
 * @DATE : 09/21/2025-08:41
 */
@Service
public class OpenAiService {

//    private final WebClient webClient;
//    private final ObjectMapper objectMapper = new ObjectMapper();
//
//    @Value("${openai.api.url}")
//    private String apiUrl;
//
//    public OpenAiService(WebClient webClient) {
//        this.webClient = webClient;
//    }
//
//    public Mono<AiAnalysisDto> getAnalysis(List<String> feedbackTexts) {
//        String combinedFeedback = String.join("\n- ", feedbackTexts);
//        String prompt = buildPrompt(combinedFeedback);
//
//        Message userMessage = new Message("user", prompt);
//
//        // Using gpt-4-1106-preview or gpt-3.5-turbo-1106 or newer models that support JSON mode
//        OpenAiRequest request = new OpenAiRequest(
//                "gpt-3.5-turbo-1106",
//                Collections.singletonList(userMessage),
//                Map.of("type", "json_object") // Enforce JSON output
//        );
//
//        return webClient.post()
//                .uri(apiUrl)
//                .bodyValue(request)
//                .retrieve()
//                .bodyToMono(OpenAiResponse.class)
//                .map(response -> parseResponse(response.getChoices().get(0).getMessage().getContent()));
//    }
//
//    private String buildPrompt(String feedback) {
//        return """
//        You are an expert HR and employee engagement analyst.
//        Analyze the following employee feedback collected from a survey.
//        The feedback is:
//        ---
//        %s
//        ---
//        Based on the feedback, provide a JSON object with the following structure:
//        {
//          "overallSentiment": "string (POSITIVE, NEGATIVE, NEUTRAL, or MIXED)",
//          "sentimentScore": "number (a float between -1.0 for extremely negative and 1.0 for extremely positive)",
//          "summary": "string (a concise summary of the key themes and topics mentioned, use bullet points with \\n for new lines)",
//          "recommendations": "string (3-5 actionable recommendations for the management to improve employee satisfaction, use bullet points with \\n for new lines)"
//        }
//        Do not include any other text or explanations outside of the JSON object.
//        """.formatted(feedback);
//    }
//
//    private AiAnalysisDto parseResponse(String jsonResponse) {
//        try {
//            // The AI's response is a JSON string, which we need to parse into our DTO
//            return objectMapper.readValue(jsonResponse, AiAnalysisDto.class);
//        } catch (Exception e) {
//            // Handle parsing exception
//            throw new RuntimeException("Failed to parse AI response", e);
//        }
//    }
}
