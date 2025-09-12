package com.edupack.Payroll.context.Models.enums;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Payroll.context.Models
 * @DATE : 08/29/2025-18:32
 */
public enum PayRateType {
    HOURLY,       // Pay based on hours worked
    SALARY,       // Fixed pay over a specified period
    COMMISSION,   // Pay based on sales performance
    BONUS,        // Additional pay for achievements
    OVERTIME,     // Pay for hours worked beyond standard workweek
    PIECE_RATE,   // Pay based on number of units produced
    CONTRACTOR,   // Pay for independent contractors or freelancers
    RETAINER,     // Pay for ongoing services regardless of hours
    TIPS          // Income from gratuities by customers
}
