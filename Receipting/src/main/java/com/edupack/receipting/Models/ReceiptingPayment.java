package com.edupack.receipting.Models;

import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.commons.jpa.Models.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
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
public class ReceiptingPayment  extends BaseEntity {
    /* Created by knowhow on 23/7/2023 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private BigDecimal amount;

//    @Column(nullable = false)
//    private LocalDateTime paymentDate;

    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private AdmissionStudent student;

    @ManyToOne
    @JoinColumn(name = "payment_method_id", nullable = false)
    private ReceiptingPaymentMethod paymentMethod;

//    @OneToMany(mappedBy = "payment")
//    private List<Receipt> receipts;
}
 