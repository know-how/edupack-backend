package com.edupack.parameters.edupackaccount.context;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.parameters.bank.context.Bank;
import com.edupack.parameters.institute.context.Institute;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import jakarta.persistence.*;

import java.util.LinkedHashMap;
import java.util.Map;

@Entity
@Getter
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SchoolAccount extends BaseEntity {

    @Column(nullable = false)
    private String bank;

    @ManyToOne
    private Institute institute;

    @Column(nullable = false)
    private String accountNumber;

    @Column(nullable = false)
    private String accountName;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bank", referencedColumnName = "name", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Bank bankEntity;

    @JsonProperty("bankDetail")
    public Map<String, Object> bankDetailSummary() {
        if (bankEntity == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", bankEntity.getId());
        map.put("name", bankEntity.getName());
        map.put("code", bankEntity.getCode());
        map.put("branch", bankEntity.getBranch());
        map.put("label", bankEntity.getName() + (bankEntity.getCode() == null ? "" : " (" + bankEntity.getCode() + ")"));
        return map;
    }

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
