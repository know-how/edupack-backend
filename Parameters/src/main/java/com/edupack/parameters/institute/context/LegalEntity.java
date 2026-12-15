package com.edupack.parameters.institute.context;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Legal entity registered under the institution (company, trust, statutory body, etc.).
 */
@Entity
@Getter
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LegalEntity extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String registrationNumber;

    private String taxId;

    private LocalDate dateRegistered;

    /** Null means the entity has no expiration. */
    private LocalDate expirationDate;

    /** Public app path used to open the stored legal document. */
    private String documentUrl;

    /** Original file name shown to the user. */
    private String documentName;

    /** Generated file name on disk (under upload.directory/legal-entities). */
    private String documentStoredName;

    private Long instituteId;

    public static LegalEntity fromCommand(CreateLegalEntityCommand command) {
        if (command == null) {
            return null;
        }
        LegalEntity entity = new LegalEntity();
        entity.update(command);
        return entity;
    }

    public void update(CreateLegalEntityCommand command) {
        this.name = command.getName();
        this.registrationNumber = command.getRegistrationNumber();
        this.taxId = command.getTaxId();
        this.dateRegistered = command.getDateRegistered();
        this.expirationDate = command.getExpirationDate();
        this.instituteId = command.getInstituteId();
    }

    public void attachDocument(String documentName, String documentStoredName, String documentUrl) {
        this.documentName = documentName;
        this.documentStoredName = documentStoredName;
        this.documentUrl = documentUrl;
    }
}
