package com.edupack.eventmanagement.model;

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
@Table(name = "event_management_registration")
public class EventManagementRegistration extends BaseEntity {

    @Column(name = "event_id", nullable = false)
    private Long eventId;
    @Column(name = "attendee_name", nullable = false)
    private String attendeeName;
    private String email;
    private String phone;
    private String organization;
    private String status = "REGISTERED";
    @Column(name = "registration_date")
    private LocalDateTime registrationDate;
    @Column(name = "attended_at")
    private LocalDateTime attendedAt;
    private String notes;
}
