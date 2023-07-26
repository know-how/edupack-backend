package com.edupack.admission.Models;

import com.edupack.commons.jpa.Stages;
import com.edupack.admission.services.commands.CreateStageCommand;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import javax.persistence.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.com.edupack.projects.Models
 * @Date 9/11/2022
 */
@Getter
@Setter
@EntityListeners(AuditingEntityListener.class)
@Entity
public class AdmissionStage  extends Stages {
    /* Created by knowhow on 9/11/2022 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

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
        this.setEnabled(updateStageCommand.getEnabled());
    }
}
 