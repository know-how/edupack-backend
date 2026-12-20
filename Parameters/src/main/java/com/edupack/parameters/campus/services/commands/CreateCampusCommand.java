package com.edupack.parameters.campus.services.commands; // Package commands

import lombok.Data;

@Data
public class CreateCampusCommand {
    private String name;
    private String code;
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
    private Long instituteId;
    private Long legalEntityId;
}
