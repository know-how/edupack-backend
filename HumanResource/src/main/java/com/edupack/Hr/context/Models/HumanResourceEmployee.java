package com.edupack.Hr.context.Models;

import com.edupack.Hr.context.services.commands.CreateEmployeeCommand;
import com.edupack.Payroll.context.Models.HumanResourcePayrollContribution;
import com.edupack.Payroll.context.Models.HumanResourcePayrollDeduction;
import com.edupack.Recruitment.context.Models.RecruitmentApplicantDetail;
import com.edupack.commons.enums.Gender;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.commons.service.UserSource;
import com.edupack.enums.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.List;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.com.edupack.projects.Models
 * @Date 5/11/2022
 */
@Getter
@Setter
@Entity
@EntityListeners(AuditingEntityListener.class)
//@Where(clause = "deleted=0")
//@Table(uniqueConstraints={@UniqueConstraint(columnNames = {"username" , "email","national_id","employee_number"})})
public class HumanResourceEmployee extends BaseEntity implements UserSource {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String firstname;

    private String middlename;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Title title;

    @Column(nullable = false)
    private String lastname;

    private Boolean enabled;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(unique = true, nullable = false)
    private String nationalId;

    @Column(unique = true, nullable = false)
    private String ecnumber;

    @Temporal(TemporalType.DATE)
    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    private Gender gender;

    private String address;

    @Temporal(TemporalType.DATE)
    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    private LocalDate joiningDate;

    private String nationality;

    @Enumerated(EnumType.STRING)
    private MaritalStatus maritalStatus;

    @ManyToMany(fetch = FetchType.LAZY, cascade = CascadeType.DETACH)
    @JsonIgnoreProperties(value = {"applications", "hibernateLazyInitializer"})
    @JoinTable(name = "employee_contributions",
            joinColumns = @JoinColumn(name = "employee_id"),
            inverseJoinColumns = @JoinColumn(name = "contribution_id")
    )
    private List<HumanResourcePayrollContribution> contributions;

    @ManyToMany(fetch = FetchType.LAZY, cascade = CascadeType.DETACH)
    @JsonIgnoreProperties(value = {"applications", "hibernateLazyInitializer"})
    @JoinTable(name = "employee_deductions",
            joinColumns = @JoinColumn(name = "employee_id"),
            inverseJoinColumns = @JoinColumn(name = "deduction_id")
    )
    private List<HumanResourcePayrollDeduction> deductions;

//    @OneToOne(mappedBy = "employee", cascade = CascadeType.ALL)
//    private HumanResourceLeaveAccrual leaveAccrual;

    @OneToOne()
    private RecruitmentApplicantDetail applicant;

    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.DETACH)
    @JsonIgnoreProperties(value = {"applications", "hibernateLazyInitializer"})
    private HumanResourceSubDepartment subDepartment;

    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.DETACH)
    @JsonIgnoreProperties(value = {"applications", "hibernateLazyInitializer"})
    private HumanResourceDepartment department;

    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.DETACH)
    @JsonIgnoreProperties(value = {"applications", "hibernateLazyInitializer"})
    private HumanResourceDesignation position;

    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.DETACH)
    @JsonIgnoreProperties(value = {"applications", "hibernateLazyInitializer"})
    private HumanResourceSection section;

    @Enumerated(EnumType.STRING)
    private EmploymentStatus employmentStatus;

    @Enumerated(EnumType.STRING)
    private EmploymentType type;

    private String religion;

    private String phoneNumber;

    @Column(nullable = true)
    private String driverLicenseNumber;

//    @OneToMany(mappedBy = "employee")
//    private List<TimeAttendance> timeAttendances;

    public static HumanResourceEmployee fromCommand(CreateEmployeeCommand employeeCommand) {

        if (employeeCommand == null) {
            return null;
        }
        HumanResourceEmployee humanResourceEmployee = new HumanResourceEmployee();
        humanResourceEmployee.update(employeeCommand);

        return humanResourceEmployee;
    }

    public void update(CreateEmployeeCommand employeeCommand) {
//        this.setUsername(employeeCommand.getUsername());
        this.setFirstname(employeeCommand.getFirstname());
        this.setLastname(employeeCommand.getLastname());
        this.setEcnumber(employeeCommand.getEcnumber());
        this.setMiddlename(employeeCommand.getMiddlename());
        this.setTitle(employeeCommand.getTitle());
        this.setGender(employeeCommand.getGender());
        this.setType(employeeCommand.getType());
        this.setEmploymentStatus(employeeCommand.getEmploymentStatus());
        this.setMaritalStatus(employeeCommand.getMaritalStatus());
        this.setEmail(employeeCommand.getEmail());
        this.setNationalId(employeeCommand.getNationalId());
        this.setDateOfBirth(employeeCommand.getDateOfBirth());
        this.setPhoneNumber(employeeCommand.getPhoneNumber());
        this.setAddress(employeeCommand.getAddress());
        this.setJoiningDate(employeeCommand.getJoiningDate());
        this.setNationality(employeeCommand.getNationality());
        this.setReligion(employeeCommand.getReligion());
        this.setEnabled(false);
        this.setDriverLicenseNumber(employeeCommand.getDriverLicenseNumber());

    }

    @Override
    @Transient
    public String getEmailForUserAccount() {
        return this.getEmail();
    }

    @Override
    @Transient
    public String getFullNameForUserAccount() {
        return this.getTitle() + ". " + this.getFirstname() + " " + this.getLastname();
    }

    @Override
    @Transient
    public String getUserSourceType() {
        return "EMPLOYEE";
    }

}
 