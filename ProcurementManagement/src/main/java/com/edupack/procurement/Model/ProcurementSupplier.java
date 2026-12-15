package com.edupack.procurement.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "procurement_supplier")
@Getter
@Setter
public class ProcurementSupplier extends BaseEntity {

    @Column(name = "name", nullable = false, length = 120)
    private String name;

    @Column(name = "phone_number", length = 60)
    private String phoneNumber;

    @Column(name = "email", length = 120)
    private String email;

    @Column(name = "address", length = 500)
    private String address;

    @Column(name = "status", length = 30)
    private String status = "ACTIVE";
}
