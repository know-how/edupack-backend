package com.edupack.receipting.Models;

import com.edupack.commons.jpa.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.math.BigDecimal;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.receipting.Models
 * @Date 23/7/2023
 */
@Entity
@Getter
@Setter
public class ReceiptingReceipt extends BaseEntity {
    /* Created by knowhow on 23/7/2023 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String receiptNumber;
    private String customerName;
    private String itemName;
    private Double itemPrice;
    private Double totalAmount;

    @Column(nullable = false)
    private BigDecimal amount;

    @ManyToOne
    @JoinColumn()
    private R