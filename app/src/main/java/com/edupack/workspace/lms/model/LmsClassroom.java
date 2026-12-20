package com.edupack.workspace.lms.model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "lms_classroom")
public class LmsClassroom extends BaseEntity {
    @Column(name = "course_id", nullable = false)
    private Long courseId;
    @Column(name = "lecturer_id")
    private Long lecturerId;
    private String title;
    private String description;
    private String platform = "EDUPACK_MEET";
    @Column(name = "meeting_link")
    private String meetingLink;
    @Column(name = "scheduled_start")
    private LocalDateTime scheduledStart;
    @Column(name = "scheduled_end")
    private LocalDateTime scheduledEnd;
    private String status = "SCHEDULED";
    @Column(name = "recording_url")
    private String recordingUrl;
    private String notes;
}
