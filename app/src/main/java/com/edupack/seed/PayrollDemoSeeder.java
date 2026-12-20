package com.edupack.seed;

import com.edupack.Hr.context.Models.HumanResourceDesignation;
import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Hr.context.Models.HumanResourceEmployeeGrade;
import com.edupack.Hr.context.Repositories.HumanResourceDesignationRepository;
import com.edupack.Hr.context.Repositories.HumanResourceEmployeeRepository;
import com.edupack.Payroll.context.Models.HumanResourcePayroll;
import com.edupack.Payroll.context.Models.HumanResourcePayrollItem;
import com.edupack.Payroll.context.Models.HumanResourcePayrollPayComponent;
import com.edupack.Payroll.context.Models.HumanResourcePayrollPayGrade;
import com.edupack.Payroll.context.Models.HumanResourcePayrollPayPeriod;
import com.edupack.Payroll.context.Models.HumanResourcePayrollPayRate;
import com.edupack.Payroll.context.Models.HumanResourcePayrollPayslip;
import com.edupack.Payroll.context.Models.enums.CalculationType;
import com.edupack.Payroll.context.Models.enums.PayComponentType;
import com.edupack.Payroll.context.Models.enums.PayRateType;
import com.edupack.Payroll.context.Repositories.HumanResourcePayrollItemRepository;
import com.edupack.Payroll.context.Repositories.HumanResourcePayrollPayComponentRepository;
import com.edupack.Payroll.context.Repositories.HumanResourcePayrollPayGradeRepository;
import com.edupack.Payroll.context.Repositories.HumanResourcePayrollPayPeriodRepository;
import com.edupack.Payroll.context.Repositories.HumanResourcePayrollPayRateRepository;
import com.edupack.Payroll.context.Repositories.HumanResourcePayrollPayslipRepository;
import com.edupack.Payroll.context.Repositories.HumanResourcePayrollRepository;
import com.edupack.admission.Models.AdmissionAcademicYear;
import com.edupack.admission.Repositories.AdmissionAcademicYearRepository;
import com.edupack.curriculummanagement.Models.CurriculumClass;
import com.edupack.curriculummanagement.Models.CurriculumCourse;
import com.edupack.curriculummanagement.Repositories.CurriculumClassRepository;
import com.edupack.curriculummanagement.Repositories.CurriculumCourseRepository;
import com.edupack.enums.PayrollStatus;
import com.edupack.workspace.models.LecturerCourseAssignment;
import com.edupack.workspace.models.LecturerProfile;
import com.edupack.workspace.repositories.LecturerAssignmentRepository;
import com.edupack.workspace.repositories.LecturerProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Component
@RequiredArgsConstructor
public class PayrollDemoSeeder {

    private final HumanResourceEmployeeRepository employeeRepository;
    private final HumanResourceDesignationRepository designationRepository;
    private final HumanResourcePayrollPayComponentRepository componentRepository;
    private final HumanResourcePayrollPayGradeRepository payGradeRepository;
    private final HumanResourcePayrollPayPeriodRepository payPeriodRepository;
    private final HumanResourcePayrollRepository payrollRepository;
    private final HumanResourcePayrollPayslipRepository payslipRepository;
    private final HumanResourcePayrollItemRepository payrollItemRepository;
    private final HumanResourcePayrollPayRateRepository payRateRepository;
    private final LecturerProfileRepository lecturerProfileRepository;
    private final LecturerAssignmentRepository lecturerAssignmentRepository;
    private final CurriculumCourseRepository courseRepository;
    private final CurriculumClassRepository classRepository;
    private final AdmissionAcademicYearRepository academicYearRepository;

    public void seed() {
        seedPayroll();
        seedLecturerLinks();
    }

    private void seedPayroll() {
        if (componentRepository.count() == 0) {
            createComponent("Base Salary", PayComponentType.BASE_SALARY, PayComponentType.BASE_SALARY, CalculationType.FLAT_AMOUNT, "1500.0000", true, false, 100);
            createComponent("Transport Allowance", PayComponentType.ALLOWANCE, PayComponentType.ALLOWANCE, CalculationType.FLAT_AMOUNT, "150.0000", true, false, 110);
            createComponent("PAYE Income Tax", PayComponentType.INCOME_TAX, PayComponentType.INCOME_TAX, CalculationType.TAX_BRACKET_LOOKUP, "15.0000", true, false, 300);
            createComponent("Pension Contribution", PayComponentType.RETIREMENT_PLAN_CONTRIBUTION, PayComponentType.RETIREMENT_PLAN_CONTRIBUTION, CalculationType.PERCENTAGE_OF_GROSS, "5.0000", true, true, 200);
            createComponent("Medical Aid", PayComponentType.HEALTH_INSURANCE, PayComponentType.HEALTH_INSURANCE, CalculationType.FLAT_AMOUNT, "50.0000", true, false, 310);
        }
        List<HumanResourceEmployee> employees = employeeRepository.findAll().stream()
                .filter(e -> !e.isDeleted())
                .sorted((a, b) -> Long.compare(a.getId(), b.getId()))
                .toList();
        if (employees.isEmpty()) {
            return;
        }
        Map<Long, HumanResourcePayrollPayGrade> payGradeByGradeId = new LinkedHashMap<>();
        if (payGradeRepository.count() == 0) {
            Map<Long, HumanResourceEmployeeGrade> grades = new LinkedHashMap<>();
            for (HumanResourceEmployee employee : employees) {
                if (employee.getPosition() != null && employee.getPosition().getGrade() != null) {
                    grades.putIfAbsent(employee.getPosition().getGrade().getId(), employee.getPosition().getGrade());
                }
            }
            for (HumanResourceEmployeeGrade grade : grades.values()) {
                HumanResourcePayrollPayGrade payGrade = new HumanResourcePayrollPayGrade();
                payGrade.setPayGradeName(grade);
                payGrade.setMinimumSalary("A1".equalsIgnoreCase(grade.getGrade()) ? new BigDecimal("1800.00") : new BigDecimal("1100.00"));
                payGrade.setMaximumSalary("A1".equalsIgnoreCase(grade.getGrade()) ? new BigDecimal("4500.00") : new BigDecimal("3000.00"));
                payGrade = payGradeRepository.save(payGrade);
                payGradeByGradeId.put(grade.getId(), payGrade);
            }
        } else {
            for (HumanResourcePayrollPayGrade pg : payGradeRepository.findAll()) {
                if (pg.getPayGradeName() != null) {
                    payGradeByGradeId.put(pg.getPayGradeName().getId(), pg);
                }
            }
        }
        for (HumanResourceDesignation designation : designationRepository.findAll()) {
            if (designation.getGrade() != null && designation.getPayGrade() == null) {
                HumanResourcePayrollPayGrade pg = payGradeByGradeId.get(designation.getGrade().getId());
                if (pg != null) {
                    designation.setPayGrade(pg);
                    designationRepository.save(designation);
                }
            }
        }
        List<HumanResourcePayrollPayPeriod> periods = new ArrayList<>(payPeriodRepository.findAll());
        LocalDate today = LocalDate.now();
        if (periods.isEmpty()) {
            HumanResourcePayrollPayPeriod previous = new HumanResourcePayrollPayPeriod();
            previous.setStartDate(today.minusMonths(1).withDayOfMonth(1));
            previous.setEndDate(today.minusMonths(1).withDayOfMonth(today.minusMonths(1).lengthOfMonth()));
            previous.setPayDate(previous.getEndDate().plusDays(2));
            periods.add(payPeriodRepository.save(previous));
            HumanResourcePayrollPayPeriod current = new HumanResourcePayrollPayPeriod();
            current.setStartDate(today.withDayOfMonth(1));
            current.setEndDate(today.withDayOfMonth(today.lengthOfMonth()));
            current.setPayDate(today.plusDays(5));
            periods.add(payPeriodRepository.save(current));
        }
        periods.sort((a, b) -> String.valueOf(a.getPayDate()).compareTo(String.valueOf(b.getPayDate())));
        HumanResourcePayrollPayPeriod activePeriod = periods.get(periods.size() - 1);

        if (payrollRepository.count() == 0) {
            for (int i = 0; i < periods.size(); i++) {
                HumanResourcePayroll payroll = new HumanResourcePayroll();
                payroll.setPayPeriod(periods.get(i));
                payroll.setPayrollDate(periods.get(i).getPayDate());
                payroll.setStatus(i == periods.size() - 1 ? PayrollStatus.COMPLETED : PayrollStatus.COMPLETED);
                payrollRepository.save(payroll);
            }
        }
        List<HumanResourcePayroll> payrolls = payrollRepository.findAll();
        payrolls.sort((a, b) -> String.valueOf(a.getPayrollDate()).compareTo(String.valueOf(b.getPayrollDate())));
        HumanResourcePayroll latestPayroll = payrolls.get(payrolls.size() - 1);

        List<HumanResourcePayrollPayComponent> components = componentRepository.findAll();
        HumanResourcePayrollPayComponent baseComponent = components.stream()
                .filter(c -> c.getComponentType() == PayComponentType.BASE_SALARY).findFirst().orElse(components.get(0));

        if (payRateRepository.count() == 0) {
            for (HumanResourceEmployee employee : employees) {
                BigDecimal salary = baseSalaryFor(employee);
                HumanResourcePayrollPayRate rate = new HumanResourcePayrollPayRate();
                rate.setEmployee(new ArrayList<>(List.of(employee)));
                rate.setPayPeriod(activePeriod);
                rate.setEffectiveDate(activePeriod.getStartDate() == null ? today.withDayOfMonth(1) : activePeriod.getStartDate());
                rate.setPayRate(salary);
                rate.setPayType(PayRateType.SALARY);
                rate.setIsActive(true);
                payRateRepository.save(rate);
            }
        }
        if (payslipRepository.count() == 0) {
            for (HumanResourceEmployee employee : employees) {
                BigDecimal gross = baseSalaryFor(employee);
                BigDecimal pension = gross.multiply(new BigDecimal("0.05")).setScale(2, RoundingMode.HALF_UP);
                BigDecimal taxable = gross.subtract(pension);
                BigDecimal tax = taxable.multiply(new BigDecimal("0.15")).setScale(2, RoundingMode.HALF_UP);
                BigDecimal medical = new BigDecimal("50.00");
                BigDecimal net = taxable.subtract(tax).subtract(medical);
                HumanResourcePayrollPayslip payslip = new HumanResourcePayrollPayslip();
                payslip.setPayroll(latestPayroll);
                payslip.setEmployee(employee);
                payslip.setGrossEarnings(gross);
                payslip.setPreTaxDeductions(pension);
                payslip.setTaxableIncome(taxable);
                payslip.setTaxAmount(tax);
                payslip.setPostTaxDeductions(medical);
                payslip.setTotalContributions(pension.add(pension));
                payslip.setNetPay(net);
                payslip = payslipRepository.save(payslip);

                HumanResourcePayrollItem item = new HumanResourcePayrollItem();
                item.setPayslip(payslip);
                item.setEmployee(employee);
                item.setPayComponent(baseComponent);
                item.setAmount(gross);
                item.setQuantity(1.0);
                item.setIsTaxable(true);
                payrollItemRepository.save(item);
            }
        }
    }

    private BigDecimal baseSalaryFor(HumanResourceEmployee employee) {
        String grade = employee.getPosition() != null && employee.getPosition().getGrade() != null
                ? employee.getPosition().getGrade().getGrade() : "";
        if (grade != null && grade.toUpperCase().startsWith("A")) {
            return new BigDecimal("1800.00");
        }
        if (grade != null && grade.toUpperCase().startsWith("B")) {
            return new BigDecimal("1400.00");
        }
        return new BigDecimal("1100.00");
    }

    private void createComponent(String name, PayComponentType type, PayComponentType identifier,
                                 CalculationType calcType, String value, boolean recurring, boolean preTax, int order) {
        HumanResourcePayrollPayComponent component = new HumanResourcePayrollPayComponent();
        component.setName(name);
        component.setComponentType(type);
        component.setSystemIdentifier(identifier);
        component.setDescription(name + " payroll component");
        component.setCalculationType(calcType);
        component.setCalculationValue(new BigDecimal(value));
        component.setIsRecurring(recurring);
        component.setIsPreTax(preTax);
        component.setIsActive(true);
        component.setProcessingOrder(order);
        componentRepository.save(component);
    }

    private void seedLecturerLinks() {
        List<HumanResourceEmployee> employees = employeeRepository.findAll();
        List<LecturerProfile> profiles = new ArrayList<>(lecturerProfileRepository.findAll());
        for (HumanResourceEmployee employee : employees) {
            if (employee.isDeleted()) {
                continue;
            }
            String title = employee.getPosition() == null || employee.getPosition().getTitle() == null
                    ? "" : employee.getPosition().getTitle().toLowerCase();
            boolean isLecturer = title.contains("lecturer") || title.contains("professor");
            boolean hasProfile = profiles.stream().anyMatch(p -> Objects.equals(p.getEmployeeId(), employee.getId()));
            if (isLecturer && !hasProfile) {
                LecturerProfile profile = new LecturerProfile();
                profile.setEmployeeId(employee.getId());
                profile.setStaffNumber(employee.getEcnumber());
                profile.setQualification("Master's Degree");
                profile.setSpecialization("Lecturer");
                profile.setOffice("Academic Block, Office " + employee.getId());
                profile.setPhone(employee.getPhoneNumber());
                profile.setMaxWeeklyHours(20);
                profile.setStatus("ACTIVE");
                profiles.add(lecturerProfileRepository.save(profile));
            }
        }
        List<HumanResourceEmployee> lecturerEmployees = employees.stream()
                .filter(e -> e.getPosition() != null && e.getPosition().getTitle() != null
                        && e.getPosition().getTitle().toLowerCase().contains("lecturer"))
                .toList();
        List<CurriculumCourse> courses = courseRepository.findAll();
        AdmissionAcademicYear academicYear = academicYearRepository.findAll().stream().findFirst().orElse(null);
        Long academicYearId = academicYear == null ? null : academicYear.getId();
        Long semesterId = academicYear == null || academicYear.getSemester() == null || academicYear.getSemester().isEmpty()
                ? null : academicYear.getSemester().get(0).getId();
        int idx = 0;
        for (HumanResourceEmployee lecturer : lecturerEmployees) {
            LecturerProfile profile = profiles.stream()
                    .filter(p -> Objects.equals(p.getEmployeeId(), lecturer.getId())).findFirst().orElse(null);
            if (profile == null) {
                continue;
            }
            List<LecturerCourseAssignment> existing = lecturerAssignmentRepository
                    .findByLecturerIdAndDeletedFalseOrderByIdDesc(profile.getId());
            List<CurriculumCourse> chosen = new ArrayList<>();
            for (int c = 0; c < Math.min(3, courses.size()); c++) {
                chosen.add(courses.get((idx * 3 + c) % courses.size()));
            }
            for (CurriculumCourse course : chosen) {
                boolean already = existing.stream().anyMatch(a -> Objects.equals(a.getCourseId(), course.getId()));
                if (already) {
                    continue;
                }
                LecturerCourseAssignment assignment = new LecturerCourseAssignment();
                assignment.setLecturerId(profile.getId());
                assignment.setCourseId(course.getId());
                assignment.setAcademicYearId(academicYearId);
                assignment.setSemesterId(semesterId);
                assignment.setRole("LECTURER");
                assignment.setWeeklyHours(4 + (idx % 3) * 2);
                assignment.setStatus("ACTIVE");
                lecturerAssignmentRepository.save(assignment);
            }
            boolean hasClass = classRepository.findAll().stream()
                    .anyMatch(cl -> Objects.equals(cl.getInstructorId(), lecturer.getId()));
            if (!hasClass && !chosen.isEmpty()) {
                CurriculumClass clazz = new CurriculumClass();
                clazz.setName(chosen.get(0).getCode() + " - Lecturer Group");
                clazz.setCourse(chosen.get(0));
                clazz.setAcademicYearId(academicYearId);
                clazz.setSemesterId(semesterId);
                clazz.setInstructorId(lecturer.getId());
                clazz.setCapacity(35);
                classRepository.save(clazz);
            }
            idx++;
        }
        log.info("[demo-seed] Payroll & lecturer links: {} employees, {} payslips, {} lecturer profiles",
                employees.size(), payslipRepository.count(), profiles.size());
    }
}
