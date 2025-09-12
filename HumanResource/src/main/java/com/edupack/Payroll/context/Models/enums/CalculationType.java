package com.edupack.Payroll.context.Models.enums;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Payroll.context.Models.enums
 * @DATE : 09/04/2025-11:40
 */
public enum CalculationType {
    // Represents a fixed, flat amount (e.g., a standard deduction, a one-time bonus)
    FLAT_AMOUNT,

    // Represents a value calculated from an hourly rate and hours worked
    HOURLY_RATE,

    // Represents a value calculated from an hourly rate, hours worked, and a multiplier (e.g., overtime at 1.5x)
    HOURLY_RATE_MULTIPLIER,

    // Represents a value calculated as a percentage of gross earnings
    PERCENTAGE_OF_GROSS,

    // Represents a complex tax calculation using tax brackets
    TAX_BRACKET_LOOKUP,

    // Represents a value based on a prorated annual salary
    PRORATED_SALARY

}
