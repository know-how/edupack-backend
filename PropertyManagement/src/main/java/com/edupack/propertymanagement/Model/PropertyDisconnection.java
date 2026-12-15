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
@Table(name = "property_disconnection")
@Getter
@Setter
public class PropertyDisconnection extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "property_id", nullable = false)
    private PropertyDetail property;

    @Column(name = "disconnection_date")
    private LocalDate disconnectionDate;

    @Column(name = "reason", length = 500)
    private String reason;

    @Column(name = "service_type", length = 64)
    private String serviceType;

    @Column(name = "reconnection_condition", length = 500)
    private String reconnectionCondition;

    @Column(name = "authorised_by", length = 120)
    private String authorisedBy;

    @Column(name = "status", length = 32)
    private String status = "ACTIVE";

    @Column(name = "entered_by", length = 120)
    private String enteredBy;
}
