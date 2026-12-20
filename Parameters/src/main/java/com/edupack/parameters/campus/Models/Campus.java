package com.edupack.parameters.campus.Models; // Package Models

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.parameters.country.context.Country;
import com.edupack.parameters.institute.context.Institute;
import com.edupack.parameters.institute.context.LegalEntity;
import com.edupack.parameters.campus.services.commands.CreateCampusCommand;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Column;

import java.util.LinkedHashMap;
import java.util.Map;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Campus extends BaseEntity {

    @Column(nullable = false)
    private String name; // e.g., "Harare Campus"

    @Column(nullable = false, unique = true)
    private String code; // e.g., "HRE"

    private String address;
    private String city;
    private String country;
    private String state;
    private String zipCode;
    private String timezone;
    private Double latitude;
    private Double longitude;
    private String taxRegistrationNumber;
    private String logoUrl;
    private String contactPerson;

    @ManyToOne
    private Institute institute;

    @Column(name = "legal_entity_id")
    private Long legalEntityId;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "country", referencedColumnName = "name", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Country countryEntity;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "legal_entity_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private LegalEntity legalEntity;

    @JsonProperty("countryInfo")
    public Map<String, Object> countryInfoSummary() {
        if (countryEntity == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", countryEntity.getId());
        map.put("name", countryEntity.getName());
        map.put("code", countryEntity.getCode());
        map.put("label", countryEntity.getName() + " (" + countryEntity.getCode() + ")");
        return map;
    }

    @JsonProperty("legalEntity")
    public Map<String, Object> legalEntitySummary() {
        if (legalEntity == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", legalEntity.getId());
        map.put("name", legalEntity.getName());
        map.put("registrationNumber", legalEntity.getRegistrationNumber());
        map.put("taxId", legalEntity.getTaxId());
        map.put("label", legalEntity.getName());
        return map;
    }

    public static Campus fromCommand(CreateCampusCommand command) {
        if (command == null)
            return null;
        Campus campus = new Campus();
        campus.update(command);
        return campus;
    }

    public void update(CreateCampusCommand command) {
        this.name = command.getName();
        this.code = command.getCode();
        this.address = command.getAddress();
        this.city = command.getCity();
        this.country = command.getCountry();
        this.state = command.getState();
        this.zipCode = command.getZipCode();
        this.timezone = command.getTimezone();
        this.latitude = command.getLatitude();
        this.longitude = command.getLongitude();
        this.taxRegistrationNumber = command.getTaxRegistrationNumber();
        this.logoUrl = command.getLogoUrl();
        this.contactPerson = command.getContactPerson();
        this.legalEntityId = command.getLegalEntityId();
    }
}
