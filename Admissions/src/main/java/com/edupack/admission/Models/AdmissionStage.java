package com.edupack.admission.Models;

import com.edupack.commons.jpa.Models.Stages;
import com.edupack.admission.services.commands.CreateStageCommand;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.com.edupack.projects.Models
 * @Date 9/11/2022
 */
@Getter
@Setter
@Entity
public class AdmissionStage  extends Stages {
    /* Created by knowhow on 9/11/2022 */

    private String description;

    private String stageType;

    private Boolean isFinal;

    public static AdmissionStage fromCommand(CreateStageCommand createStageCommand){
        if (createStageCommand == null) {
            return null;
        }

        AdmissionStage admissionStage = new AdmissionStage();
        admissionStage.update(createStageCommand);

        return admissionStage;
    }

    public void update(CreateStageCommand updateStageCommand) {
        this.setName(updateStageCommand.getName());
        this.setPriority(updateStageCommand.getPriority());
        this.setDescription(updateStageCommand.getDescription());
        this.setStageType(updateStageCommand.getStageType());
        this.setIsFinal(updateStageCommand.getIsFinal());
    }
}
 