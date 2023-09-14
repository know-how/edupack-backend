package com.edupack.Leave.context.Models;

import com.edupack.Leave.context.services.commands.CreateLeaveType;
import com.edupack.commons.jpa.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

@Entity
@Getter
@Setter
public class HumanResourceLeaveType extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String description;

    private String eligibilityCriteria;

    private int duration;

    private String accrualRate;

    private int maximumAccumulation;

    private String documentationRequirements;

    private String approvalProcess;

    private boolean carryoverAllowed;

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

    }
}
