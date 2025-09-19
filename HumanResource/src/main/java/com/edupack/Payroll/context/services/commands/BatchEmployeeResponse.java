package com.edupack.Payroll.context.services.commands;

import lombok.Data;

import java.util.List;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Payroll.context.services.commands
 * @DATE : 09/10/2025-12:28
 */
@Data
public class BatchEmployeeResponse {
    private List<String> errors;
    private String message;
}
