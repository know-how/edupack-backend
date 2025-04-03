package com.edupack.Leave.context.Models;

import com.edupack.Leave.context.services.commands.CreateLeaveType;
import com.edupack.commons.jpa.Models.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Leave.context.Models
 * @Date 15/09/2023
 */
@Entity
@Getter
@Setter
public class HumanResourceLeaveType extends BaseEntity {
// (e.g., Annual Leave, Sick Leave, Maternity Leave, Paternity Leave, Bereavement Leave, Study Leave).
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String description;

    private String eligibilityCriteria;

    private Integer duration;

     private Boolean isPaid;

    private Double accrualRate;

    private Integer maximumAccumulation;

    private String documentationRequirements;

    private Boolean carryoverAllowed;

    private String usageRestrictions;


    public static HumanResourceLeaveType fromCommand(CreateLeaveType createLeaveType){
        if(createLeaveType == null){
            return null;
        }

        HumanResourceLeaveType humanResourceLeaveType = new HumanResourceLeaveType();
        humanResourceLeaveType.update(createLeaveType);
        return humanResourceLeaveType;
    }

    public void update(CreateLeaveType updateLeaveType){
            this.setName(updateLeaveType.getName());
            this.setDescription(updateLeaveType.getDescription());
            this.setEligibilityCriteria(updateLeaveType.getEligibilityCriteria());
            this.setDuration(updateLeaveType.getDuration());
            this.setMaximumAccumulation(updateLeaveType.getMaximumAccumulation());
            this.setDocumentationRequirements(updateLeaveType.getDocumentationRequirements());
            this.setCarryoverAllowed(updateLeaveType.getCarryoverAllowed());
            this.setUsageRestrictions(updateLeaveType.getUsageRestrictions());
    }
}
