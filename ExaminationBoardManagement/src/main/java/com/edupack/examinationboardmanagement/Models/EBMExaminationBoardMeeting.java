package com.edupack.examinationboardmanagement.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.examinationboardmanagement.Models.enums.MeetingStatus;
import com.edupack.examinationboardmanagement.services.commands.CreateEBMExaminationBoardMeeting;
import com.edupack.usermanager.user.model.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.val;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.examinationboardmanagement.Models
 * @DATE : 06/22/2025
 */
@Entity
@Getter
@Setter
public class EBMExaminationBoardMeeting extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false , length = 200)
    private String Title;


    private LocalDateTime meetingDateTime;

    @Column(length = 200)
    private String location;

    @Column(columnDefinition = "TEXT")
    private String agenda;

    @ManyToOne(fetch = FetchType.LAZY)
    private User chairperson;

    @Enumerated(EnumType.STRING)
    private MeetingStatus status;

    @Column(nullable = false , columnDefinition ="TEXT")
    private String minutes;

    @ManyToMany
    @JoinTable(
            name = "meeting_attendees",
            joinColumns = @JoinColumn(name ="meeting_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private Set<User> attendees = new HashSet<>();

    public static EBMExaminationBoardMeeting fromCommand(CreateEBMExaminationBoardMeeting createEBMExaminationBoardMeeting) {
        if (createEBMExaminationBoardMeeting == null)
            return null;

        val ebmExaminationBoardMeeting = new EBMExaminationBoardMeeting();
        ebmExaminationBoardMeeting.update(createEBMExaminationBoardMeeting);
        return ebmExaminationBoardMeeting;
    }

    public void update(CreateEBMExaminationBoardMeeting createEBMExaminationBoardMeeting) {
        this.setTitle(createEBMExaminationBoardMeeting.getTitle());
        this.setMeetingDateTime(createEBMExaminationBoardMeeting.getMeetingDateTime());
        this.setLocation(createEBMExaminationBoardMeeting.getLocation());
        this.setAgenda(createEBMExaminationBoardMeeting.getAgenda());
        this.setStatus(createEBMExaminationBoardMeeting.getStatus());
        this.setMinutes(createEBMExaminationBoardMeeting.getMinutes());
    }
}
