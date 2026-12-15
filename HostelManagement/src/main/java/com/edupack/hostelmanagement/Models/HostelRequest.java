package com.edupack.hostelmanagement.Models;

import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.hostelmanagement.Models.Enums.HostelRequestStatus;
import com.edupack.hostelmanagement.services.commands.CreateHostelRequest;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import java.time.LocalDate;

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

    @NotBlank
    private String requestType;

    @NotBlank
    private String description;

    private Boolean is_completed = false;

    @Enumerated(EnumType.STRING)
    private HostelRequestStatus status = HostelRequestStatus.PENDING;

    @ManyToOne
    @JoinColumn(name = "student_id")
    private AdmissionStudent student;

    @ManyToOne
    @JoinColumn(name = "hostel_id")
    private HostelDetail hostel;

    @ManyToOne
    @JoinColumn(name = "preferred_category_id")
    private HostelRoomCategory preferredCategory;

    @ManyToOne
    @JoinColumn(name = "allocated_room_id")
    private HostelRoom allocatedRoom;

    @Column(length = 1000)
    private String adminNotes;

    private LocalDate preferredCheckInDate;

    private LocalDate preferredCheckOutDate;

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
        this.setPreferredCheckInDate(updateRequest.getPreferredCheckInDate());
        this.setPreferredCheckOutDate(updateRequest.getPreferredCheckOutDate());
        if (updateRequest.getStatus() != null) {
            this.setStatus(updateRequest.getStatus());
        }
        if (this.getStatus() == null) {
            this.setStatus(HostelRequestStatus.PENDING);
        }
        this.setIs_completed(this.getStatus() == HostelRequestStatus.ALLOCATED
                || this.getStatus() == HostelRequestStatus.CANCELLED);
    }
}
 