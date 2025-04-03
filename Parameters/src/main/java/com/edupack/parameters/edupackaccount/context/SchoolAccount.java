package com.edupack.parameters.edupackaccount.context;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.parameters.institute.context.Institute;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import jakarta.persistence.*;

@Entity
@Getter
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SchoolAccount extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false)
    private String bank;

    @ManyToOne
    private Institute institute;

    @Column(nullable = false)
    private String accountNumber;

    @Column(nullable = false)
    private String accountName;

    public static SchoolAccount fromCommand(CreateSchoolAccountCommand createSchoolAccountCommand) {


        if (createSchoolAccountCommand == null) {
            return null;
        }
        SchoolAccount schoolAccount = new SchoolAccount();
        schoolAccount.update(createSchoolAccountCommand);
        return schoolAccount;
    }

    public void update(CreateSchoolAccountCommand createSchoolAccountCommand) {
        this.accountName = createSchoolAccountCommand.getAccountName();
        this.accountNumber = createSchoolAccountCommand.getAccountNumber();
        this.bank = createSchoolAccountCommand.getBank();
    }
}
