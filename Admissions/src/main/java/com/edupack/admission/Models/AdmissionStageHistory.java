package com.edupack.admission.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.admission.services.commands.CreateStageHistory;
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
public class AdmissionStageHistory extends BaseEntity {
    /* Created by knowhow on 9/11/2022 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String comment;
    private String outcome;

    @ManyToOne
    private AdmissionStage stage;

    @ManyToOne
    private HumanResourceEmployee employee;

    @ManyToOne
    private AdmissionStudent student;

    public static AdmissionStageHistory fromCommand(CreateStageHistory createStageHistory){
        if (createStageHistory == null) {
            return null;
        }
        AdmissionStageHistory admissionStageHistory = new AdmissionStageHistory();
        admissionStageHistory.setComment(createStageHistory.getComment());
        admissionStageHistory.setOutcome(createStageHistory.getOutcome());

        return admissionStageHistory;
    }
}
 