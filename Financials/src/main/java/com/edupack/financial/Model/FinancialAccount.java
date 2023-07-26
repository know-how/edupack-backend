package com.edupack.financial.Model;

import com.edupack.commons.jpa.BaseEntity;
import lombok.Getter;
import lombok.Setter;
import org.bouncycastle.asn1.isismtt.x509.Admissions;

import javax.persistence.*;
import java.math.BigDecimal;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.financial.Model
 * @Date 24/7/2023
 */
@Entity
@Getter
@Setter
public class FinancialAccount extends BaseEntity {
    /* Created by knowhow on 24/7/2023 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String accountNumber;

    private String accountType;

    private BigDecimal balance;

    @ManyToOne
    private Admissions student;

    @ManyToOne
    private Vendor vendor;

    @OneToMany(mappedBy = "account", cascade = CascadeType.ALL)
    private List<Transaction> transactions;
}
 