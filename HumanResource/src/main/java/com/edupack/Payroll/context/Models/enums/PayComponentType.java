package com.edupack.Payroll.context.Models.enums;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Payroll.context.Models.enums
 * @DATE : 09/08/2025-09:34
 */
public enum PayComponentType {
    // Core System-critical types
    BASE_SALARY,
    INCOME_TAX,

    // Other potential system-critical tax types
    SOCIAL_SECURITY_TAX,
    MEDICARE_TAX,

    // General types for user-defined components
    GENERIC_EARNING,
    GENERIC_PRE_TAX_DEDUCTION,
    GENERIC_POST_TAX_DEDUCTION,
    GENERIC_CONTRIBUTION,

    // Specific but configurable earning types
    OVERTIME_PAY,
    BONUS,
    COMMISSION ,
    HAZARD_PAY ,

    // Specific but configurable deduction types
    HEALTH_INSURANCE,
    RETIREMENT_PLAN_CONTRIBUTION ,
    UNION_DUES ,
    CHILD_SUPPORT,
    LOAN_REPAYMENT ,

    // Other configurable types
    GIFT_CARD,
    REIMBURSEMENT,
    ALLOWANCE
}
