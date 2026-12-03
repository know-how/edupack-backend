package com.edupack.parameters.campus.Models; // Package Models

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.parameters.institute.context.Institute;
import com.edupack.parameters.campus.services.commands.CreateCampusCommand;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Column;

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
    }
}
