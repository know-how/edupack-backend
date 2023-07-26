package com.edupack.hr.context.services.Create;

import com.edupack.hr.context.models.HumanResourceEmployee;
import com.edupack.parameters.bank.context.Bank;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import javax.persistence.FetchType;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;
import javax.validation.constraints.NotBlank;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.context.com.edupack.projects.services.Create
 * @Date 15/11/2022
 */
@Data
public class CreateEmployeeBankDetailes {
    /* Created by knowhow on 15/11/2022 */

    @JsonIgnore
    private long id;

    @NotBlank(message = "Bank should be associated with an employee")
    private long employee;

    @NotBlank(message = "Bank should be provided")
    private long bank;

    @NotBlank(message = "Bank branch should be provided")
    private String branch;

    @NotBlank(message = "Bank account name should be provided")
    private String accountName;

    @NotBlank(message = "Bank account number should be provided")
    private long accountNumber;
}
 