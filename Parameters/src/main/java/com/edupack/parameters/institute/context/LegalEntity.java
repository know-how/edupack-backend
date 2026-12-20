package com.edupack.parameters.institute.context;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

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

    @Column(name = "institute_id")
    private Long instituteId;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "institute_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Institute institute;

    @JsonProperty("institute")
    public Map<String, Object> instituteSummary() {
        if (institute == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", institute.getId());
        map.put("name", institute.getName());
        map.put("email", institute.getEmail());
        map.put("telephone", institute.getTelephone());
        map.put("type", institute.getType());
        map.put("label", institute.getName());
        return map;
    }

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
