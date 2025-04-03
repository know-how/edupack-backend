package com.edupack.Leave.context.Models;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Leave.context.services.commands.CreateLeaveAccrual;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.Date;
import java.util.Date;


/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Leave.context.Models
 * @Date 15/09/2023
 */
@Entity
@Getter
@Setter
public class HumanResourceLeaveAccrual extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(cascade = CascadeType.ALL)
    private HumanResourceEmployee employee;

    @Column(nullable = false)
    @Temporal(TemporalType.DATE)
    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    private LocalDate accrualDate;

    @Column(nullable = false)
    private Double accrualDays;

    public static HumanResourceLeaveAccrual fromCommand(CreateLeaveAccrual createLeaveAccrual){
        if (createLeaveAccrual == null){
            return  null;
        }

        HumanResourceLeaveAccrual humanResourceLeaveAccrual = new HumanResourceLeaveAccrual();
        humanResourceLeaveAccrual.update(createLeaveAccrual);
        return humanResourceLeaveAccrual;
    }

    public void update(CreateLeaveAccrual updateLeaveAccrual){
        this.setAccrualDate(updateLeaveAccrual.getAccrualDate());
        this.setAccrualDays(updateLeaveAccrual.getAccrualDays());
    }
}
