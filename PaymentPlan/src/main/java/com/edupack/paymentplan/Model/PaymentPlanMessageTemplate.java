package com.edupack.paymentplan.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "payment_plan_message_template")
@Getter
@Setter
public class PaymentPlanMessageTemplate extends BaseEntity {

    @Column(name = "template", length = 2000)
    private String template;
}
