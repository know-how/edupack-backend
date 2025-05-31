package com.edupack.Leave.context.Models;

import com.edupack.Leave.context.services.commands.CreateLeaveAttachmentType;
import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Leave.context.Models
 * @DATE : 05/22/2025
 */
@Entity
@Getter
@Setter
public class HumanResourceLeaveAttachmentType extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String documentName;

    private Boolean required;

    public static HumanResourceLeaveAttachmentType fromCommand(CreateLeaveAttachmentType createLeaveAttachmentType) {
        if (createLeaveAttachmentType == null) return null;
        HumanResourceLeaveAttachmentType humanResourceLeaveAttachmentType = new HumanResourceLeaveAttachmentType();
        humanResourceLeaveAttachmentType.update(createLeaveAttachmentType);
        return humanResourceLeaveAttachmentType;
    }

    public void update(CreateLeaveAttachmentType createLeaveAttachmentType){
        this.setDocumentName(createLeaveAttachmentType.getDocumentName());
        this.setRequired(createLeaveAttachmentType.getRequired());
    }
}
