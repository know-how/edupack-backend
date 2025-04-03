package com.edupack.Payroll.context.services.serviceImpl;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Payroll.context.Models.*;
import com.edupack.Payroll.context.Repositories.HumanResourcePayrollItemRepository;
import com.edupack.Payroll.context.Repositories.HumanResourcePayrollPayComponentRepository;
import com.edupack.Payroll.context.Repositories.HumanResourcePayrollPayRateRepository;
import com.edupack.Payroll.context.Repositories.HumanResourcePayrollRepository;
import com.edupack.Payroll.context.services.HumanResourcePayrollCalculationService;
import com.edupack.enums.PayrollStatus;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Date;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.HumanResourcePayroll.context.services.serviceImpl
 * @DATE : 01/23/2025
 */
@Service
public class HumanResourcePayrollCalculationServiceImpl implements HumanResourcePayrollCalculationService {

    private final HumanResourcePayrollRepository payrollRepository;
    private final HumanResourcePayrollPayRateRepository payRateRepository;
    private final HumanResourcePayrollItemRepository payrollItemRepository;
    private final HumanResourcePayrollPayComponentRepository humanResourcePayrollPayComponentRepository;

    public HumanResourcePayrollCalculationServiceImpl(HumanResourcePayrollRepository payrollRepository, HumanResourcePayrollPayRateRepository payRateRepository, HumanResourcePayrollItemRepository payrollItemRepository, HumanResourcePayrollPayComponentRepository humanResourcePayrollPayComponentRepository) {
        this.payrollRepository = payrollRepository;
        this.payRateRepository = payRateRepository;
        this.payrollItemRepository = payrollItemRepository;
        this.humanResourcePayrollPayComponentRepository = humanResourcePayrollPayComponentRepository;
    }


    @Override
    public HumanResourcePayroll generatePayrollForPayPeriod(HumanResourcePayrollPayPeriod payPeriod) {
        HumanResourcePayroll payroll = new HumanResourcePayroll();
        payroll.setPayPeriod(payPeriod);
        payroll.setPayrollDate(LocalDate.now());
        payroll.setStatus(PayrollStatus.PENDING);
        return payrollRepository.save(payroll);

    }


    @Override
    public List<HumanResourcePayrollItem> calculatePayForEmployee(
            HumanResourceEmployee employee,
            HumanResourcePayroll payroll
    ) {
        List<HumanResourcePayrollItem> payrollItems = new ArrayList<>();
        // 1. Retrieve the active pay rate for the employee
        HumanResourcePayrollPayRate activePayRate = payRateRepository.findFirstByEmployeeIdAndActiveIsTrueOrderByEffectiveDateDesc(employee.getId())
                .orElseThrow(() -> new EntityNotFoundException("No active pay rate found"));

        // 2. Calculate basic salary or hourly wages
        HumanResourcePayrollItem pay = calculateBasePay(employee, payroll, activePayRate);
        payrollItems.add(pay);

        // 3. Add recurring deductions
        List<HumanResourcePayrollItem> deductions = addRecurringDeductions(employee, payroll);
        payrollItems.addAll(deductions);

        // 4. Add recurring contributions
        List<HumanResourcePayrollItem> contributions = addRecurringContributions(employee, payroll);
        payrollItems.addAll(contributions);

        // 5. Calculate Taxes ( This could be a complex area depending on the rules)
        // In this example this component will be added as deduction
        List<HumanResourcePayrollItem> taxItems = calculateTaxes(employee, payroll, activePayRate);
        payrollItems.addAll(taxItems);

        return payrollItemRepository.saveAll(payrollItems);

    }

    private HumanResourcePayrollItem calculateBasePay(
            HumanResourceEmployee employee,
            HumanResourcePayroll payroll,
            HumanResourcePayrollPayRate activePayRate
    ) {
        HumanResourcePayrollItem payrollItem = new HumanResourcePayrollItem();
        payrollItem.setPayroll(payroll);
        payrollItem.setEmployee(employee);
        payrollItem.setCreatedAt(LocalDateTime.now());
        payrollItem.setUpdatedAt(LocalDateTime.now());

        if (activePayRate.getPayType().equalsIgnoreCase("Hourly")) {
            // In a real system this should come from a Time Sheet or something similar
            double hoursWorked = 40; // example
            payrollItem.setQuantity(hoursWorked);
            payrollItem.setAmount(hoursWorked * activePayRate.getPayRate());
        } else {
            // For salary get a monthly pay
            payrollItem.setAmount(activePayRate.getPayRate());
        }
        // Retrieve the base salary/hourly rate component (create if it does not exist)
        HumanResourcePayrollPayComponent basicPayComponent =  humanResourcePayrollPayComponentRepository.findById(1L)
                .orElseThrow(()->new EntityNotFoundException("Basic pay not found"));
       // basicPayComponent.setId(1L); // Set a predefined ID
        payrollItem.setPayComponent(basicPayComponent);

        return payrollItem;
    }

    private List<HumanResourcePayrollItem> addRecurringDeductions(
            HumanResourceEmployee employee,
            HumanResourcePayroll payroll
    ) {
        List<HumanResourcePayrollItem> payrollItems = new ArrayList<>();
        // 3. Get recurring deductions for the employee for the current pay period
        // Here we are retrieving all deductions, in a real system we should consider active deductions and their time windows
        List<HumanResourcePayrollDeduction> deductions = employee.getDeductions();

        for (HumanResourcePayrollDeduction deduction : deductions) {
            HumanResourcePayrollItem deductionPayrollItem = new HumanResourcePayrollItem();
            deductionPayrollItem.setPayroll(payroll);
            deductionPayrollItem.setEmployee(employee);
            deductionPayrollItem.setAmount(deduction.getAmount());
            deductionPayrollItem.setCreatedAt(LocalDateTime.now());
            deductionPayrollItem.setUpdatedAt(LocalDateTime.now());

            HumanResourcePayrollPayComponent deductionPayComponent = new HumanResourcePayrollPayComponent();
            deductionPayComponent.setId(2L); // Set a predefined ID
            deductionPayrollItem.setPayComponent(deductionPayComponent);

            payrollItems.add(deductionPayrollItem);
        }
        return payrollItems;

    }

    private List<HumanResourcePayrollItem> addRecurringContributions(HumanResourceEmployee employee, HumanResourcePayroll payroll) {
        List<HumanResourcePayrollItem> payrollItems = new ArrayList<>();
        // 3. Get recurring deductions for the employee for the current pay period
        // Here we are retrieving all contributions, in a real system we should consider active contributions and their time windows
        List<HumanResourcePayrollContribution> contributions = employee.getContributions();

        for (HumanResourcePayrollContribution contribution : contributions) {
            HumanResourcePayrollItem contributionPayrollItem = new HumanResourcePayrollItem();
            contributionPayrollItem.setPayroll(payroll);
            contributionPayrollItem.setEmployee(employee);
            contributionPayrollItem.setAmount(contribution.getEmployeeAmount()); // Add the employee contribution part
            contributionPayrollItem.setCreatedAt(LocalDateTime.now());
            contributionPayrollItem.setUpdatedAt(LocalDateTime.now());

            HumanResourcePayrollPayComponent contributionPayComponent = new HumanResourcePayrollPayComponent();
            contributionPayComponent.setId(3L); // Set a predefined ID
            contributionPayrollItem.setPayComponent(contributionPayComponent);

            payrollItems.add(contributionPayrollItem);

            HumanResourcePayrollItem companyContributionPayrollItem = new HumanResourcePayrollItem();
            companyContributionPayrollItem.setPayroll(payroll);
            companyContributionPayrollItem.setEmployee(employee);
            companyContributionPayrollItem.setAmount(contribution.getCompanyAmount()); //Add the company contribution part
            companyContributionPayrollItem.setCreatedAt(LocalDateTime.now());
            companyContributionPayrollItem.setUpdatedAt(LocalDateTime.now());

            HumanResourcePayrollPayComponent companyContributionPayComponent = new HumanResourcePayrollPayComponent();
            companyContributionPayComponent.setId(4L);
            companyContributionPayrollItem.setPayComponent(companyContributionPayComponent);

            payrollItems.add(companyContributionPayrollItem);

        }
        return payrollItems;

    }

    private List<HumanResourcePayrollItem> calculateTaxes(
            HumanResourceEmployee employee,
            HumanResourcePayroll payroll,
            HumanResourcePayrollPayRate activePayRate
    ) {
        List<HumanResourcePayrollItem> taxItems = new ArrayList<>();

        // Get the income to use to calculate the taxes
        double income = activePayRate.getPayRate();
        // This code is very basic, in a real payroll system taxes are based in a combination of tax brackets, and many factors
        double taxRate = 0.15;
        double taxAmount = income * taxRate;

        HumanResourcePayrollItem taxPayrollItem = new HumanResourcePayrollItem();
        taxPayrollItem.setPayroll(payroll);
        taxPayrollItem.setEmployee(employee);
        taxPayrollItem.setAmount(taxAmount);
        taxPayrollItem.setIsTaxable(true);
        taxPayrollItem.setCreatedAt(LocalDateTime.now());
        taxPayrollItem.setUpdatedAt(LocalDateTime.now());
        // Retrieve the taxes component (create if it does not exist)
        HumanResourcePayrollPayComponent taxComponent = new HumanResourcePayrollPayComponent();
        taxComponent.setId(5L);
        taxPayrollItem.setPayComponent(taxComponent);
        taxItems.add(taxPayrollItem);
        return taxItems;
    }

}
