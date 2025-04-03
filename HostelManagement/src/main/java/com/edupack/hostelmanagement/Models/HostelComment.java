package com.edupack.hostelmanagement.Models;

import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.hostelmanagement.services.commands.CreateHostelComment;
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
public class HostelComment extends BaseEntity {
    /* Created by knowhow on 28/7/2023 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Comment should be provided")
    private String message;


    @NotBlank(message = "Amenity name should be provided")
    private AdmissionStudent student;

    @ManyToOne
    @JoinColumn(name = "hostel_id")
    private HostelDetail hostel;

    public static HostelComment fromCommand(CreateHostelComment createHostelComment){
        if (createHostelComment == null) {
            return null;
        }
        HostelComment hostelComment = new HostelComment();
        hostelComment.update(createHostelComment);
        return hostelComment;

    }

    private void update(CreateHostelComment updateComment) {
        this.setMessage(updateComment.getMessage());
    }
}
 