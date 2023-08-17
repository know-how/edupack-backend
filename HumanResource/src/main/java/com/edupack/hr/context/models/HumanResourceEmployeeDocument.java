package com.edupack.hr.context.models;

import com.edupack.hr.context.services.Create.CreateDocument;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Where;

import javax.persistence.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.com.edupack.projects.Models
 * @Date 8/11/2022
 */
@Getter
@Setter
@Entity
//@Where(clause = "deleted=0")
public class HumanResourceEmployeeDocument {
    /* Created by knowhow on 8/11/2022 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String file;

    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    private HumanResourceEmployee employee;

    public static HumanResourceEmployeeDocument fromCommand(CreateDocument createDocument) {
        if (createDocument == null) {
            return null;
        }

        HumanResourceEmployeeDocument humanResourceEmployeeDocument = new HumanResourceEmployeeDocument();
        humanResourceEmployeeDocument.update(createDocument);
        return humanResourceEmployeeDocument;
    }

    public void update(CreateDocument updateQualifications) {
        this.setName(updateQualifications.getName());
        this.setFile(updateQualifications.getFile());
        this.setDescription(updateQualifications.getDescription());
    }

}
 