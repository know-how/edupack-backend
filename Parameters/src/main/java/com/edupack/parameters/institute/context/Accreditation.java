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

@Entity
@Getter
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Accreditation extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String issuingBody;

    private LocalDate dateIssued;

    /** Accreditation expiry date (null when it does not expire). */
    private LocalDate expiryDate;

    /** Next renewal date. */
    private LocalDate renewalDate;

    /** Next scheduled review date. */
    private LocalDate reviewDate;

    private String attachmentUrl;

    private String attachmentName;

    private String attachmentStoredName;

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

    public static Accreditation fromCommand(CreateAccreditationCommand command) {
        if (command == null) {
            return null;
        }
        Accreditation entity = new Accreditation();
        entity.update(command);
        return entity;
    }

    public void update(CreateAccreditationCommand command) {
        this.name = command.getName();
        this.issuingBody = command.getIssuingBody();
        this.dateIssued = command.getDateIssued();
        this.expiryDate = command.getExpiryDate();
        this.renewalDate = command.getRenewalDate();
        this.reviewDate = command.getReviewDate();
        this.instituteId = command.getInstituteId();
    }

    public void attachDocument(String attachmentName, String attachmentStoredName, String attachmentUrl) {
        this.attachmentName = attachmentName;
        this.attachmentStoredName = attachmentStoredName;
        this.attachmentUrl = attachmentUrl;
    }
}
