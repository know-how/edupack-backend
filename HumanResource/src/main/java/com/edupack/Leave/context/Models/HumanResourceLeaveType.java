package com.edupack.Leave.context.Models;

import com.edupack.Leave.context.services.commands.CreateLeaveType;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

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

    // The name of the leave type (e.g., "Annual Leave", "Sick Leave").
    private String name;

    //A detailed explanation of the leave type.
    private String description;

    //Rules or conditions an employee must meet to qualify for this leave (e.g., "Must have completed 6 months of service").
    private String eligibilityCriteria;

    //The maximum duration of this leave type, likely in days.
    private Integer duration;

    //A boolean flag indicating whether this leave type is paid (true) or unpaid (false).
    private Boolean isPaid;

    //The rate at which employees accumulate leave days (e.g., 1.5 days per month).
    private Double accrualRate;

    //The maximum number of leave days an employee can accumulate for this type (e.g., 30 days).
    private Integer maximumAccumulation;


    // This JPA annotation defines a one-to-many relationship. In this case, one HumanResourceLeaveType can have multiple HumanResourceLeaveAttachmentType (e.g., for "Sick Leave," you might require a "Doctor's Note" and a "Medical Certificate").
    @OneToMany
    private List<HumanResourceLeaveAttachmentType> documentationRequirements;

    //A boolean flag indicating whether unused leave days can be carried over to the next period.
    private Boolean carryoverAllowed;

    // Any specific rules or restrictions on how this leave can be used (e.g., "Cannot be taken during peak season").
    private String usageRestrictions;

    @OneToMany(mappedBy = "leaveType", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore // IMPORTANT: Prevents infinite loops during JSON serialization
    private Set<HumanResourceLeaveCalendar> calendarEntries = new HashSet<>();

    // A flag to indicate if this leave type should be automatically created each year.
    private Boolean isRecurring;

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
            this.setIsRecurring(updateLeaveType.getIsRecurring());
            this.setDescription(updateLeaveType.getDescription());
            this.setEligibilityCriteria(updateLeaveType.getEligibilityCriteria());
            this.setDuration(updateLeaveType.getDuration());
            this.setMaximumAccumulation(updateLeaveType.getMaximumAccumulation());
            this.setIsPaid(updateLeaveType.getIsPaid());
            this.setAccrualRate(updateLeaveType.getAccrualRate());
            this.setCarryoverAllowed(updateLeaveType.getCarryoverAllowed());
            this.setUsageRestrictions(updateLeaveType.getUsageRestrictions());
    }
}
