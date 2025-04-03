package com.edupack.parameters.bank.context;

import com.edupack.commons.jpa.Models.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;

/**
 * @author Wilson Chiviti
 * @created 20/06/2020 - 13:59
 * @project transactions-engine
 */
@Data
@EqualsAndHashCode(callSuper = true)
@EntityListeners(AuditingEntityListener.class)
@Entity
@Table(name = "banks")
public class Bank extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false, unique = true)
    private String name;

    private String code;

    public static Bank fromCommand(BankCommand createDto) {

        if (createDto == null) {
            return null;
        }

        Bank bank = new Bank();
        bank.setName(createDto.getName());
        bank.setCode(createDto.getCode());

        return bank;
    }

    public void update(BankCommand bankCommand) {
        this.setName(bankCommand.getName());
        this.setCode(bankCommand.getCode());
    }

}
