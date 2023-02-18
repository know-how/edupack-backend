package com.edupack.hr.context.models;

import com.edupack.commons.jpa.BaseEntity;
import com.edupack.hr.context.services.Create.CreateEmployeeCommand;
import com.edupack.hr.context.services.Update.UpdateEmployeeCommand;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Where;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import javax.persistence.*;
import java.util.Date;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.Models
 * @Date 5/11/2022
 */
@Getter
@Setter
@Entity
@EntityListeners(AuditingEntityListener.class)
@Where(clause = "deleted=0")
//@Table(uniqueConstraints={@UniqueConstraint(columnNames = {"username" , "email","national_id","employee_number"})})
public class HumanResourceEmployee extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false)
    private String firstname;

    private String middlename;

    private String title;

    @Column(nullable = false)
    private String lastname;

    private boolean enabled;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(unique = true, nullable = false)
    private String nationalId;

    @Column(unique = true, nullable = false)
    private String ecnumber;

    @Temporal(TemporalType.DATE)
    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    private Date  dateOfBirth;

    @Enumerated(EnumType.STRING)
    private Gender gender;


    private String address;

    @Temporal(TemporalType.DATE)
    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    private Date joiningDate;

    private String nationality;
    private String maritalStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    private HumanResourceSubDepartment subDepartment;

    @ManyToOne(fetch = FetchType.LAZY)
    private HumanResourceDepartment department;

    @ManyToOne(fetch = FetchType.LAZY)
    private HumanResourceDesignation position;


//    @ManyToOne
//    @JoinColumn(name = "section_id")
//    private HumanResourceSection section;

    @Enumerated(EnumType.STRING)
    private Employee status;

    private String religion;

    private String phoneNumber;

    private String driverLicenseNumber;

    public static HumanResourceEmployee fromCommand(CreateEmployeeCommand employeeCommand) {

        if (employeeCommand == null) {
            return null;
        }
        HumanResourceEmployee humanResourceEmployee = new HumanResourceEmployee();
        humanResourceEmployee.update((UpdateEmployeeCommand) employeeCommand);

        return humanResourceEmployee;
    }

    public void update(UpdateEmployeeCommand employeeCommand) {
//        this.setUsername(employeeCommand.getUsername());
        this.setEmail(employeeCommand.getEmail());
        this.setFirstname(employeeCommand.getFirstName());
        this.setMiddlename(employeeCommand.getMiddlename());
        this.setTitle(employeeCommand.getTitle());
        this.setStatus(employeeCommand.getStatus());
        this.setReligion(employeeCommand.getReligion());
        this.setReligion(employeeCommand.getReligion());
        this.setGender(employeeCommand.getGender());
        this.setLastname(employeeCommand.getLastName());
        this.setNationalId(employeeCommand.getNationalId());
        this.setDateOfBirth(employeeCommand.getDateOfBirth());
        this.setAddress(employeeCommand.getAddress());
        this.setNationality(employeeCommand.getNationality());
        this.setPhoneNumber(employeeCommand.getPhoneNumber());
        this.setEcnumber(employeeCommand.getEcnumber());
        this.setMaritalStatus(employeeCommand.getMaritalStatus());
        this.setJoiningDate(employeeCommand.getJoiningDate());
        this.setTitle(employeeCommand.getTitle());
        this.setEmail(employeeCommand.getEmail());
        this.setEnabled(true);
        this.setDriverLicenseNumber(employeeCommand.getDriverLicenseNumber());
    }

}
 