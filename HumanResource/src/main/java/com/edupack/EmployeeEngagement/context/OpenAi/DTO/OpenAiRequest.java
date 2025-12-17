package com.edupack.EmployeeEngagement.context.OpenAi.DTO;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.EmployeeEngagement.context.OpenAi.DTO
 * @DATE : 09/21/2025-09:06
 */
@Data
@AllArgsConstructor
public class OpenAiRequest {
    private String model;
    private List<Message> messages;
    @JsonProperty("response_format")
    private Map<String, String> responseFormat; // To enforce JSON output
}
