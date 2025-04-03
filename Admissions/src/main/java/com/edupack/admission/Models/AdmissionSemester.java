package com.edupack.admission.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.admission.services.commands.CreateSemester;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.admission.com.edupack.settings.com.edupack.projects.Models
 * @Date 12/11/2022
 */
@Getter
@Setter
@Entity
public class AdmissionSemester extends BaseEntity {
    /* Created by knowhow on 12/11/2022 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique=true, nullable = false)
    private String name;

    private String description;

    public static AdmissionSemester fromCommand(CreateSemester createSemester){
        if (createSemester == null) {
            return null;
        }

        AdmissionSemester admissionSemester = new AdmissionSemester();
        admissionSemester.update(createSemester);

        return admissionSemester;
    }

    public void update(CreateSemester updateSemester) {
        this.setName(updateSemester.getName());
        this.setDescription(updateSemester.getDescription());
    }
}
 