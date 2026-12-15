package com.edupack.parameters.institute.context;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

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

    private Long instituteId;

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
