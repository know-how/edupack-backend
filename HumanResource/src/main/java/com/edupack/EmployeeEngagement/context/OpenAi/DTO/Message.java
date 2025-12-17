package com.edupack.EmployeeEngagement.context.OpenAi.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.EmployeeEngagement.context.OpenAi.DTO
 * @DATE : 09/21/2025-09:10
 */
@Data
@AllArgsConstructor
public class Message {
    private String role;
    private String content;
}
