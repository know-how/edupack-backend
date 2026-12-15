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
@Table(name = "property_ownership")
@Getter
@Setter
public class PropertyOwnership extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "property_id", nullable = false)
    private PropertyDetail property;

    @Column(name = "cession_number", nullable = false, unique = true)
    private Integer cessionNumber;

    @Column(name = "cession_date")
    private LocalDate cessionDate;

    @Column(name = "nature_of_change", length = 255)
    private String natureOfChange;

    @Column(name = "new_owner", length = 255)
    private String newOwner;

    @Column(name = "previous_owner_name", length = 255)
    private String previousOwnerName;

    @Column(name = "previous_owner_id", length = 64)
    private String previousOwnerId;

    @Column(name = "previous_owner_contact", length = 64)
    private String previousOwnerContact;

    @Column(name = "year_of_purchase")
    private LocalDate yearOfPurchase;

    @Column(name = "year_sold")
    private LocalDate yearSold;

    @Column(name = "posted_by", length = 120)
    private String postedBy;
}
