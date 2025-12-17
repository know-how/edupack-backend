package com.edupack.EmployeeEngagement.context.OpenAi.DTO;

import lombok.Data;

import java.util.List;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.EmployeeEngagement.context.OpenAi.DTO
 * @DATE : 09/21/2025-09:13
 */
@Data
public class OpenAiResponse {
    private List<Choice> choices;
}
