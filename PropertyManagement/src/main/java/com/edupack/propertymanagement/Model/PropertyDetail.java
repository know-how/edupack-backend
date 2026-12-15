package com.edupack.propertymanagement.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "property_detail")
@Getter
@Setter
public class PropertyDetail extends BaseEntity {

    @Column(name = "account_number", nullable = false, unique = true, length = 64)
    private String accountNumber;

    @Column(name = "house_number", length = 64)
    private String houseNumber;

    @Column(name = "stand_number", length = 64)
    private String standNumber;

    @Column(name = "stand_size")
    private Double standSize;

    @Column(name = "establishment_year")
    private Integer establishmentYear;

    @Column(name = "property_value", precision = 19, scale = 2)
    private BigDecimal propertyValue;

    @Column(name = "ownership_type", length = 64)
    private String ownershipType;

    @Column(name = "latitude")
    private Double latitude;

    @Column(name = "longitude")
    private Double longitude;

    @Column(name = "water_connection")
    private Boolean waterConnection;

    @Column(name = "sewer_connection")
    private Boolean sewerConnection;

    @Column(name = "meter_number")
    private Long meterNumber;

    @Column(name = "meter_status", length = 64)
    private String meterStatus;

    @Column(name = "file_number", unique = true, length = 64)
    private String fileNumber;

    @Column(name = "file_barcode", unique = true, length = 64)
    private String fileBarcode;
}
