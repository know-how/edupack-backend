package com.edupack.hostelmanagement.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.hostelmanagement.services.commands.CreateHostelAmenity;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hostelmanagement.Models
 * @Date 28/7/2023
 */
@Entity
@Getter
@Setter
public class HostelAmenity extends BaseEntity {
    /* Created by knowhow on 28/7/2023 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String description;

    private String availability;

    private Double cost;

    private String rulesAndRegulations;

    private Boolean accessibility;

    private String additionalServices;

//    @OneToMany(mappedBy = "amenities")
//    private List<HotelAmenities> hotelAmenities;

    public static HostelAmenity fromCommand(CreateHostelAmenity createAmenity){
        if (createAmenity == null) {
            return null;
        }
        HostelAmenity hostelAmenity = new HostelAmenity();
        hostelAmenity.update(createAmenity);
        return hostelAmenity;

    }

    public void update(CreateHostelAmenity updateAmenity) {
        this.setName(updateAmenity.getName());
        this.setDescription(updateAmenity.getDescription());
        this.setAvailability(updateAmenity.getAvailability());
        this.setCost(updateAmenity.getCost());
        this.setRulesAndRegulations(updateAmenity.getRulesAndRegulations());
        this.setAccessibility(updateAmenity.getAccessibility());
        this.setAdditionalServices(updateAmenity.getAdditionalServices());
    }
}
 