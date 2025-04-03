package com.edupack.hostelmanagement.Models;

import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.hostelmanagement.services.commands.CreateHostelRequest;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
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
public class HostelRequest extends BaseEntity {
    /* Created by knowhow on 23/7/2023 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String requestType;

    @NotBlank
    private String description;

    private Boolean is_completed;

    @ManyToOne
    @JoinColumn(name = "student_id")
    private AdmissionStudent student;

    @ManyToOne
    @JoinColumn(name = "hostel_id")
    private HostelDetail hostel;

    public static HostelRequest fromCommand(CreateHostelRequest createHostelRequest){
        if(createHostelRequest == null){
            return null;
        }

        HostelRequest hostelRequest = new HostelRequest();
        hostelRequest.update(createHostelRequest);
        return hostelRequest;
    }

    public void update(CreateHostelRequest updateRequest){
        this.setDescription(updateRequest.getDescription());
        this.setRequestType(updateRequest.getRequest_type());
        this.setIs_completed(false);
    }
}
 