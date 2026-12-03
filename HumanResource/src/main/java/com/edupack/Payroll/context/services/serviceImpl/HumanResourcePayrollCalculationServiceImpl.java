// In com/edupack/Payroll/context/services/serviceImpl/HumanResourcePayrollCalculationServiceImpl.java
package com.edupack.Payroll.context.services.serviceImpl;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Hr.context.Repositories.HumanResourceEmployeeRepository;
import com.edupack.Payroll.context.Models.*;
import com.edupack.Payroll.context.Models.enums.PayComponentType;
import com.edupack.Payroll.context.Models.enums.PayRateType;
import com.edupack.Payroll.context.Repositories.*;
import com.edupack.Payroll.context.services.HumanResourcePayrollCalculationService;
import com.edupack.enums.PayrollStatus;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
public class HumanResourcePayrollCalculationServiceImpl implements HumanResourcePayrollCalculationService {

    private final HumanResourcePayrollRepository payrollRepository;
    private final HumanResourcePayrollPayslipRepository payslipRepository;
    private final HumanResourcePayrollPayRateRepository payRateRepository;
    private final HumanResourcePayrollPayComponentRepository payComponentRepository;
    private final HumanResourcePayrollTaxBracketRepository taxBracketRepository;
    private final HumanResourceEmployeeRepository employeeRepository; // Assuming you have this

    public HumanResourcePayrollCalculationServiceImpl(
            HumanResourcePayrollRepository payrollRepository,
            HumanResourcePayrollPayslipRepository payslipRepository,
            HumanResourcePayrollPayRateRepository payRateRepository,
            HumanResourcePayrollPayComponentRepository payComponentRepository,
            HumanResourcePayrollTaxBracketRepository taxBracketRepository,
            HumanResourceEmployeeRepository employeeRepository) {
        this.payrollRepository = payrollRepository;
        this.payslipRepository = payslipRepository;
        this.payRateRepository = payRateRepository;
        this.payComponentRepository = payComponentRepository;
        this.taxBracketRepository = taxBracketRepository;
        this.employeeRepository = employeeRepository;
    }

    @Override
    @Transactional
    public HumanResourcePayroll generatePayrollForPayPeriod(HumanResourcePayrollPayPeriod payPeriod) {
        // 1. Create the main Payroll record for this period
        HumanResourcePayroll payroll = new HumanResourcePayroll();
        payroll.setPayPeriod(payPeriod);
        payroll.setPayrollDate(LocalDate.now());
        payroll.setStatus(PayrollStatus.PROCESSING);
        payrollRepository.save(payroll);

        // 2. Get all active employees to be paid
        List<HumanResourceEmployee> activeEmployees = employeeRepository.findAllByDeletedIsFalseAndActiveIsTrue();

        // 3. For each employee, calculate their payslip
        for (HumanResourceEmployee employee : activeEmployees) {
            calculateAndSavePayslipForEmployee(employee, payroll);
        }

        // 4. Finalize the payroll run
        payroll.setStatus(PayrollStatus.COMPLETED);
        return payrollRepository.save(payroll);
    }

    private void calculateAndSavePayslipForEmployee(HumanResourceEmployee employee, HumanResourcePayroll payroll) {
        HumanResourcePayrollPayslip payslip = new HumanResourcePayrollPayslip();
        payslip.setEmployee(employee);
        payslip.setPayroll(payroll);

        // Find the employee's active pay rate
        HumanResourcePayrollPayRate activePayRate = payRateRepository.findFirstByEmployeeIdAndActiveIsTrueOrderByEffectiveDateDesc(employee.getId())
                .orElseThrow(() -> new EntityNotFoundException("No active pay rate found for employee ID: " + employee.getId()));

        // --- PAYROLL LIFECYCLE CALCULATION ---

        // Step 1: Calculate Gross Earnings
        calculateGrossEarnings(payslip, activePayRate);

        // Step 2 & 5: Process Deductions and Contributions (Pre-Tax and Post-Tax)
        processDeductions(payslip, employee);
        processContributions(payslip, employee);

        // Step 3: Calculate Taxable Income
        BigDecimal taxableIncome = payslip.getGrossEarnings().subtract(payslip.getPreTaxDeductions());
        payslip.setTaxableIncome(taxableIncome.compareTo(BigDecimal.ZERO) > 0 ? taxableIncome : BigDecimal.ZERO);

        // Step 4: Calculate Taxes
        calculateTaxes(payslip);

        // Step 6: Calculate Net Pay
        BigDecimal netPay = payslip.getTaxableIncome().subtract(payslip.getTaxAmount()).subtract(payslip.getPostTaxDeductions());
        payslip.setNetPay(netPay);

        // Save the fully calculated payslip and its items
        payslipRepository.save(payslip);
    }

    private void calculateGrossEarnings(HumanResourcePayrollPayslip payslip, HumanResourcePayrollPayRate activePayRate) {
        // This example only calculates base pay. A real system would also add overtime, bonuses, etc.
        BigDecimal baseAmount = BigDecimal.ZERO;
        if (activePayRate.getPayType() == PayRateType.SALARY) {
            baseAmount = activePayRate.getPayRate(); // Assuming this is the pay for the period
        } else if (activePayRate.getPayType() == PayRateType.HOURLY) {
            // In a real system, hours should come from a timesheet.
            BigDecimal hoursWorked = BigDecimal.valueOf(40.0); // Example
            baseAmount = activePayRate.getPayRate().multiply(hoursWorked);
        }

        // Find the "Base Salary" pay component by its name (robust) instead of ID (brittle)
        HumanResourcePayrollPayComponent basePayComponent = payComponentRepository.findByName("Base Salary")
                .orElseThrow(() -> new EntityNotFoundException("'Base Salary' PayComponent not found in database."));

        HumanResourcePayrollItem basePayItem = new HumanResourcePayrollItem();
        basePayItem.setEmployee(payslip.getEmployee());
        basePayItem.setPayComponent(basePayComponent);
        basePayItem.setAmount(baseAmount);
        payslip.addPayrollItem(basePayItem);

        payslip.setGrossEarnings(baseAmount);
    }

    private void processDeductions(HumanResourcePayrollPayslip payslip, HumanResourceEmployee employee) {
        List<HumanResourcePayrollDeduction> deductions = employee.getDeductions(); // Assuming this fetches active deductions
        for (HumanResourcePayrollDeduction deduction : deductions) {
            HumanResourcePayrollItem item = new HumanResourcePayrollItem();
            item.setEmployee(employee);
            item.setPayComponent(deduction.getPayComponent());
            item.setAmount(deduction.getAmount().negate()); // Deductions are negative
            payslip.addPayrollItem(item);

            // Categorize as pre-tax or post-tax based on the linked PayComponent
            if (Boolean.TRUE.equals(deduction.getPayComponent().getIsPreTax())) {
                payslip.setPreTaxDeductions(payslip.getPreTaxDeductions().add(deduction.getAmount()));
            } else {
                payslip.setPostTaxDeductions(payslip.getPostTaxDeductions().add(deduction.getAmount()));
            }
        }
    }

    private void processContributions(HumanResourcePayrollPayslip payslip, HumanResourceEmployee employee) {
        List<HumanResourcePayrollContribution> contributions = employee.getContributions();
        for (HumanResourcePayrollContribution contribution : contributions) {
            // Employee's part of the contribution
            if (contribution.getEmployeeAmount().compareTo(BigDecimal.ZERO) > 0) {
                HumanResourcePayrollItem item = new HumanResourcePayrollItem();
                item.setEmployee(employee);
                item.setPayComponent(contribution.getPayComponent());
                item.setAmount(contribution.getEmployeeAmount().negate()); // It's a deduction from pay
                payslip.addPayrollItem(item);

                if (Boolean.TRUE.equals(contribution.getPayComponent().getIsPreTax())) {
                    payslip.setPreTaxDeductions(payslip.getPreTaxDeductions().add(contribution.getEmployeeAmount()));
                } else {
                    payslip.setPostTaxDeductions(payslip.getPostTaxDeductions().add(contribution.getEmployeeAmount()));
                }
            }

            // Company's part (doesn't affect net pay, but should be recorded)
            if (contribution.getCompanyAmount().compareTo(BigDecimal.ZERO) > 0) {
                // You might have a separate component for "Company Contribution"
                // For simplicity, we just add to the total here.
                payslip.setTotalContributions(payslip.getTotalContributions().add(contribution.getCompanyAmount()));
            }
            payslip.setTotalContributions(payslip.getTotalContributions().add(contribution.getEmployeeAmount()));
        }
    }

    private void calculateTaxes(HumanResourcePayrollPayslip payslip) {
        BigDecimal taxableIncome = payslip.getTaxableIncome();
        if (taxableIncome.compareTo(BigDecimal.ZERO) <= 0) {
            payslip.setTaxAmount(BigDecimal.ZERO);
            return;
        }

        // 1. Fetch all applicable tax brackets, sorted by income level
        List<HumanResourcePayrollTaxBracket> allBrackets = taxBracketRepository.findAllByOrderByMinimumIncomeAsc();

        BigDecimal totalTax = BigDecimal.ZERO;
        BigDecimal remainingIncome = taxableIncome;

        // 2. Iterate through each bracket and calculate the tax for the portion of income in that bracket
        for (HumanResourcePayrollTaxBracket bracket : allBrackets) {
            // If the remaining income is zero, we are done.
            if (remainingIncome.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }

            // Determine the income range for the current bracket
            BigDecimal bracketMin = bracket.getMinimumIncome();
            // Use a very large number for the upper bound if it's null (representing "and above")
            BigDecimal bracketMax = (bracket.getMaximumIncome() != null)
                    ? bracket.getMaximumIncome()
                    : new BigDecimal("99999999999999");

            // Calculate how much of the income falls into this bracket
            BigDecimal incomeInThisBracket = BigDecimal.ZERO;
            if (taxableIncome.compareTo(bracketMin) > 0) {
                BigDecimal bracketWidth = bracketMax.subtract(bracketMin);
                incomeInThisBracket = remainingIncome.min(bracketWidth);
            }

            // Calculate the tax for this slice of income
            BigDecimal taxForThisBracket = incomeInThisBracket.multiply(
                    BigDecimal.valueOf(bracket.getTaxRate() / 100.0));
            totalTax = totalTax.add(taxForThisBracket);

            // Subtract the taxed portion from the remaining income
            remainingIncome = remainingIncome.subtract(incomeInThisBracket);
        }

        totalTax = totalTax.setScale(4, RoundingMode.HALF_UP);
        payslip.setTaxAmount(totalTax);

        // 3. Create the payslip item for the total tax amount
        if (totalTax.compareTo(BigDecimal.ZERO) > 0) {
            HumanResourcePayrollPayComponent taxComponent = payComponentRepository.findFirstBySystemIdentifier(PayComponentType.INCOME_TAX)
                    .orElseThrow(() -> new EntityNotFoundException("A PayComponent with the system identifier 'INCOME_TAX' is not configured in the database."));

            HumanResourcePayrollItem taxItem = new HumanResourcePayrollItem();
            taxItem.setEmployee(payslip.getEmployee());
            taxItem.setPayComponent(taxComponent);
            taxItem.setAmount(totalTax.negate()); // Tax is a deduction from pay
            payslip.addPayrollItem(taxItem);
        }
    }
    // This method from the original logic is now obsolete, as the logic is integrated into generatePayrollForPayPeriod
    @Override
    public List<HumanResourcePayrollItem> calculatePayForEmployee(HumanResourceEmployee employee, HumanResourcePayroll payroll) {
        // DEPRECATED: This method should not be used directly.
        // The new process calculates a full payslip, not just a list of items.
        throw new UnsupportedOperationException("Use generatePayrollForPayPeriod to process payroll.");
    }
}