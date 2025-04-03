package com.edupack.Payroll.context.Models;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Payroll.context.services.commands.CreatePayrollItem;
import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Payroll.context.Models
 * @DATE : 01/22/2025
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
public class HumanResourcePayrollItem extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "payroll_id")
    private HumanResourcePayroll payroll;

    @ManyToOne
    @JoinColumn(name = "employee_id")
    private HumanResourceEmployee employee;


    @ManyToOne
    @JoinColumn(name = "pay_component_id")
    private HumanResourcePayrollPayComponent payComponent;

    private Double amount;
    private Double quantity;
    private Boolean isTaxable;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static HumanResourcePayrollItem fromCommand(CreatePayrollItem createPayrollItem){
        if (createPayrollItem == null){
            return null;
        }
        HumanResourcePayrollItem payrollItem = new HumanResourcePayrollItem();
        payrollItem.update(createPayrollItem);
        return payrollItem;
    }

    public void update(CreatePayrollItem createPayrollItem) {
        this.setAmount(createPayrollItem.getAmount());
        this.setQuantity(createPayrollItem.getQuantity());
        this.setIsTaxable(createPayrollItem.getIsTaxable());
        this.setCreatedAt(createPayrollItem.getCreatedAt());
        this.setUpdatedAt(createPayrollItem.getUpdatedAt());
    }
}
