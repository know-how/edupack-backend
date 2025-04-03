package com.edupack.hostelmanagement.Models;

import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.hostelmanagement.services.commands.CreateHostelHistory;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.Date;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hostelmanagement.Models
 * @Date 23/7/2023
 */
@Entity
@Getter
@Setter
public class HostelHistory  extends BaseEntity {
    /* Created by knowhow on 23/7/2023 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @Temporal(TemporalType.DATE)
    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    private LocalDate checkInDate;

    @Column(nullable = false)
    @Temporal(TemporalType.DATE)
    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    private LocalDate checkOutDate;

    @ManyToOne
    @JoinColumn(name = "room_id")
    private HostelRoom room;

    @ManyToOne
    @JoinColumn(name = "student_id")
    private AdmissionStudent student;

    public static HostelHistory fromCommand(CreateHostelHistory createHostelHistory){
        if (createHostelHistory == null) {
            return null;
        }
        HostelHistory hostelHistory = new HostelHistory();
        hostelHistory.update(createHostelHistory);
        return hostelHistory;

    }

    private void update(CreateHostelHistory updateHostelHistory) {
        this.setCheck_in_date(updateHostelHistory.getCheck_in_date());
        this.setCheck_out_date(updateHostelHistory.getCheck_out_date());
    }
}
 