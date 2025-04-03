package com.edupack.hostelmanagement.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.hostelmanagement.services.commands.CreateHostelMaintenance;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hostelmanagement.Models
 * @Date 28/7/2023
 */
@Entity
@Getter
@Setter
public class HostelMaintenance extends BaseEntity {
    /* Created by knowhow on 28/7/2023 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String description;

    @NotBlank
    private String status;

    @NotBlank
    private String assignedTo;

    @ManyToOne
    @JoinColumn(name = "hostel_id")
    private HostelDetail hostel;

    public static HostelMaintenance fromCommand(CreateHostelMaintenance createHostelMaintenance){
        if(createHostelMaintenance == null){
            return null;
        }

        HostelMaintenance hostelMaintenance = new HostelMaintenance();
        hostelMaintenance.update(createHostelMaintenance);
        return hostelMaintenance;
    }

    public void update(CreateHostelMaintenance updateHostelMaintenance){
        this.setDescription(updateHostelMaintenance.getDescription());
        this.setStatus(updateHostelMaintenance.getStatus());
        this.setAssignedTo(updateHostelMaintenance.getAssignedTo());
    }
}
 