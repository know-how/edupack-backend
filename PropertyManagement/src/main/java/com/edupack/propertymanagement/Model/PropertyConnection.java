package com.edupack.propertymanagement.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "property_connection")
@Getter
@Setter
public class PropertyConnection extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "disconnection_id", nullable = false)
    private PropertyDisconnection disconnection;

    @Column(name = "reconnection_date")
    private LocalDate reconnectionDate;

    @Column(name = "notes", length = 500)
    private String notes;

    @Column(name = "authorised_by", length = 120)
    private String authorisedBy;

    @Column(name = "authorisation_proof", length = 1000)
    private String authorisationProof;

    @Column(name = "entered_by", length = 120)
    private String enteredBy;
}
