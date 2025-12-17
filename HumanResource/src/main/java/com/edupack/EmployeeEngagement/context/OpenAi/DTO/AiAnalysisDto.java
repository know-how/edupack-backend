package com.edupack.EmployeeEngagement.context.OpenAi.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.EmployeeEngagement.context.OpenAi
 * @DATE : 09/21/2025-08:57
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AiAnalysisDto {
    private String overallSentiment;
    private double sentimentScore;
    private String summary;
    private String recommendations;
}
