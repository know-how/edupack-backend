package com.edupack.eventmanagement.model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "event_management_event")
public class EventManagementEvent extends BaseEntity {

    @Column(nullable = false)
    private String title;
    private String description;
    @Column(name = "event_type")
    private String eventType = "MEETING";
    private String category;
    @Column(name = "start_date_time", nullable = false)
    private LocalDateTime startDateTime;
    @Column(name = "end_date_time")
    private LocalDateTime endDateTime;
    @Column(name = "all_day")
    private Boolean allDay = false;
    private String venue;
    private String organizer;
    @Column(name = "organizer_email")
    private String organizerEmail;
    private String department;
    @Column(name = "campus_name")
    private String campusName;
    private String visibility = "PUBLIC";
    private String status = "PLANNED";
    private Integer capacity;
    @Column(name = "registered_count")
    private Integer registeredCount = 0;
    @Column(name = "requires_registration")
    private Boolean requiresRegistration = false;
    @Column(name = "registration_deadline")
    private LocalDate registrationDeadline;
    private String color = "#2563eb";
    private String notes;
}
