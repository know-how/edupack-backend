package com.edupack.Recruitment.context.models;

import com.edupack.Recruitment.context.services.commands.CreateVacant;
import com.edupack.commons.jpa.BaseEntity;
import com.edupack.hr.context.models.HumanResourceSubDepartment;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;
import org.w3c.dom.Text;

import javax.persistence.*;
import java.util.Date;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.models
 * @Date 15/11/2022
 */
@Entity
@Getter
@Setter
public class RecruitmentJobVacant extends BaseEntity {
    /* Created by knowhow on 15/11/2022 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private HumanResourceSubDepartment subDepartment;

    @ManyToOne
    private RecruitmentJobCategory category;

    @Temporal(TemporalType.DATE)
    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    private Date openning_date;

    @Temporal(TemporalType.DATE)
    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    private Date closing_date;

    private String title;
    private String description;

    public static RecruitmentJobVacant fromCommand(CreateVacant createVacant){
        if (createVacant == null) {
            return null;
        }
        RecruitmentJobVacant recruitmentJobVacant = new RecruitmentJobVacant();
        recruitmentJobVacant.update(createVacant);
        return recruitmentJobVacant;
    }

    public void update(CreateVacant updateVacant) {
        this.setTitle(updateVacant.getTitle());
        this.setDescription(updateVacant.getDescription());
        this.setClosing_date(updateVacant.getClosing_date());
        this.setOpenning_date(updateVacant.getOpenning_date());
    }


}
 