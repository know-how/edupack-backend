package com.edupack.Leave.context.Models;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Leave.context.services.commands.CreateLeaveLedger;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Leave.context.Models
 * @Date 8/11/2022
 */
@Entity
@Getter
@Setter
public class HumanResourceLeaveLedger extends BaseEntity {

    @OneToOne(cascade = CascadeType.ALL)
    private HumanResourceEmployee employee;

    @OneToOne(cascade = CascadeType.ALL)
    private HumanResourceLeaveType leaveType;

    @Column(nullable = false)
    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    private LocalDate transactionDate;

    @Column
    private String transactionType;

    @Column(precision = 19, scale = 4)
    private BigDecimal debit;

    @Column(precision = 19, scale = 4)
    private BigDecimal credit;

    @Column(precision = 19, scale = 4)
    private BigDecimal runningBalance;

    @Column
    private String reference;

    @Column(columnDefinition = "TEXT")
    private String notes;

    public static HumanResourceLeaveLedger fromCommand(CreateLeaveLedger createLeaveLedger) {
        if (createLeaveLedger == null) {
            return null;
        }

        HumanResourceLeaveLedger humanResourceLeaveLedger = new HumanResourceLeaveLedger();
        humanResourceLeaveLedger.update(createLeaveLedger);
        return humanResourceLeaveLedger;
    }

    public void update(CreateLeaveLedger updateLeaveLedger) {
        this.setTransactionDate(updateLeaveLedger.getTransactionDate());
        this.setTransactionType(updateLeaveLedger.getTransactionType());
        this.setDebit(updateLeaveLedger.getDebit());
        this.setCredit(updateLeaveLedger.getCredit());
        this.setRunningBalance(updateLeaveLedger.getRunningBalance());
        this.setReference(updateLeaveLedger.getReference());
        this.setNotes(updateLeaveLedger.getNotes());
    }
}
 