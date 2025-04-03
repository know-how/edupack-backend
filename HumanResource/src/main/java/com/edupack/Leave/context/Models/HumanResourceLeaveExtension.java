package com.edupack.Leave.context.Models;

import com.edupack.Leave.context.services.commands.CreateLeaveExtension;
import com.edupack.commons.jpa.Models.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.com.edupack.projects.Models
 * @Date 8/11/2022
 */
@Entity
@Getter
@Setter
public class HumanResourceLeaveExtension extends BaseEntity {
    /* Created by knowhow on 8/11/2022 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    private HumanResourceLeaveApplication originalLeave;

    private String reason;

    private Integer extensionDays;

    private String supportingDocumentation;

    public static HumanResourceLeaveExtension fromCommand(CreateLeaveExtension createLeaveExtension){
        if(createLeaveExtension == null){
            return null;
        }

        HumanResourceLeaveExtension leaveExtension = new HumanResourceLeaveExtension();
        leaveExtension.update(createLeaveExtension);
        return leaveExtension;
    }

    public void update(CreateLeaveExtension createLeaveExtension){
        this.setReason(createLeaveExtension.getReason());
        this.setExtensionDays(createLeaveExtension.getExtensionDays());
        this.setSupportingDocumentation(createLeaveExtension.getSupportingDocumentation());
    }
}
 