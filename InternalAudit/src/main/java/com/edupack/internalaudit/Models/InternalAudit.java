package com.edupack.internalaudit.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.internalaudit.services.commands.CreateInternalAudit;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.internalaudit.Models
 * @Date 28/09/2023
 */
@Entity
@Getter
@Setter
public class InternalAudit extends BaseEntity {


    private String module;
    private String url;
    private String action;
    private String employeeName;
    private String oldData; // Stores the JSON of the entity before the change
    private String newData; // Stores the JSON of the entity after the change

    public static InternalAudit fromCommand(CreateInternalAudit createInternalAudit){
        if (createInternalAudit == null){
            return null;
        }
        InternalAudit internalAudit= new InternalAudit();
        internalAudit.update(createInternalAudit);
        return internalAudit;
    }

    public void update(CreateInternalAudit updateInternalAudit){
        this.setModule(updateInternalAudit.getModule());
        this.setUrl(updateInternalAudit.getUrl());
        this.setAction(updateInternalAudit.getAction());
        this.setEmployeeName(updateInternalAudit.getEmployeeName());
        this.setOldData(updateInternalAudit.getOldData());
        this.setNewData(updateInternalAudit.getNewData());
    }
}
