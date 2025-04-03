package com.edupack.billing.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

/**
 * @author yoyo
 * @Project IntelliJ IDEA
 * @Package com.tollgate.models
 * @Date 29/3/2023
 */
@Entity
@Getter
@Setter
public class VehicleDetails extends BaseEntity {
    /* Created by yoyo on 29/3/2023 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String vehicle_rfd_id;

    private String vehicle_reg_number;

    private String vehicle_video_location;

    @OneToOne
    @JsonIgnoreProperties(value = {"applications", "hibernateLazyInitializer"})
    private VehicleClasses vehicle_class;

}
 