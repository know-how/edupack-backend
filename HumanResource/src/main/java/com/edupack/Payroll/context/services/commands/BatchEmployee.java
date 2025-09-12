package com.edupack.Payroll.context.services.commands;

import lombok.Data;

import java.util.List;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Payroll.context.services.commands
 * @DATE : 09/10/2025-12:16
 */
@Data
public class BatchEmployee {
    private Long deductionId;
    private List<Long> employeesIds;
}
