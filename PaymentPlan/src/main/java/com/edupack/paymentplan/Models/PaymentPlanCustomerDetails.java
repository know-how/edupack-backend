package com.edupack.paymentplan.Models;

import com.edupack.commons.enums.Gender;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.enums.Title;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.paymentplan.Models
 * @Date 28/09/2023
 */
@Entity
@Getter
@Setter
public class PaymentPlanCustomerDetails extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String firstname;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Title title;

    @Column(nullable = false)
    private String lastname;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(unique = true, nullable = false)
    private String nationalId;

    private String phoneNumber;

    @Enumerated(EnumType.STRING)
    private Gender gender;

    private String address;
}
