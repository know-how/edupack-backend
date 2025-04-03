package com.edupack.hostelmanagement.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.hostelmanagement.services.commands.CreateHostel;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hostelmanagement.Models
 * @Date 23/7/2023
 */
@Entity
@Getter
@Setter
public class HostelDetail extends BaseEntity {
    /* Created by knowhow on 23/7/2023 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String name;

    @NotBlank
    private String address;

    private int total_rooms;

    public static HostelDetail fromCommand(CreateHostel createHostel){
        if (createHostel == null) {
            return null;
        }
        HostelDetail hostelDetails = new HostelDetail();
        hostelDetails.update(createHostel);
        return hostelDetails;

    }

    public void update(CreateHostel updateHostel) {
        this.setName(updateHostel.getName());
        this.setAddress(updateHostel.getAddress());
        this.setTotal_rooms(updateHostel.getTotal_rooms());
    }
}
 