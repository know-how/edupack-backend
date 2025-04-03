package com.edupack.Payroll.api;

import com.edupack.Payroll.context.Models.HumanResourcePayroll;
import com.edupack.Payroll.context.Models.HumanResourcePayrollItem;
import com.edupack.Payroll.context.Models.HumanResourcePayrollPayPeriod;
import com.edupack.Payroll.context.services.HumanResourcePayrollCalculationService;
import com.edupack.Payroll.context.services.HumanResourcePayrollPayPeriodService;
import com.edupack.Payroll.context.services.HumanResourcePayrollService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Payroll.api
 * @DATE : 01/23/2025
 */
@RestController
@Tag(name = "Human Resource Payroll")
@RequestMapping("/v1/hr/payroll")
public class HumanResourcePayrollPayslipController {
//    private final HumanResourcePayrollCalculationService payrollCalculationService;
//    private final HumanResourcePayrollPayPeriodService payPeriodService;
//    private final HumanResourcePayrollService payrollService;
//
//
//    public HumanResourcePayrollPayslipController(
//            HumanResourcePayrollCalculationService payrollCalculationService,
//            HumanResourcePayrollPayPeriodService payPeriodService,
//            HumanResourcePayrollService payrollService
//    ) {
//        this.payrollCalculationService = payrollCalculationService;
//        this.payPeriodService = payPeriodService;
//        this.payrollService = payrollService;
//    }
//    @GetMapping("/generate-payroll-for-pay-period/{payPeriodId}")
//    @Operation(summary = "Generate Payroll for all employees of the given pay period")
//    public List<HumanResourcePayrollItem> generatePayrollForPayPeriod(@PathVariable Long payPeriodId){
//        HumanResourcePayrollPayPeriod payPeriod =  payPeriodService.findById(payPeriodId);
//        HumanResourcePayroll payroll = payrollCalculationService.generatePayrollForPayPeriod(payPeriod);
//
//        return payroll.getEmployee().stream().map(employee -> {
//            return payrollCalculationService.calculatePayForEmployee(employee, payroll);
//        }).collect(Collectors.toList());
//    }
//
//    @GetMapping("/generate-payslip-by-payroll-id/{payrollId}")
//    @Operation(summary = "Generate Payslip by payroll id")
//    public List<HumanResourcePayrollItem> generatePayslip(@PathVariable Long payrollId){
//        HumanResourcePayroll payroll =  payrollService.findById(payrollId);
//        return payroll.getPayrollItem();
//    }

}
