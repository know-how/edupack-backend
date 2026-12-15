package com.edupack.vouchermanagement.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "voucher_virement")
@Getter
@Setter
public class VoucherVirement extends BaseEntity {

    @Column(name = "amount", precision = 19, scale = 4)
    private BigDecimal amount;

    @Column(name = "debit_vote_code", length = 64)
    private String debitVoteCode;

    @Column(name = "credit_vote_code", length = 64)
    private String creditVoteCode;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "status", length = 32)
    private String status = "PENDING";

    @Column(name = "authorised_by", length = 120)
    private String authorisedBy;

    @Column(name = "posted_by", length = 120)
    private String postedBy;
}
