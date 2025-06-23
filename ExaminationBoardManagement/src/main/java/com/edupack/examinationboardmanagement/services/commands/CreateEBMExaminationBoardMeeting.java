package com.edupack.examinationboardmanagement.services.commands;

import com.edupack.examinationboardmanagement.Models.enums.MeetingStatus;
import com.edupack.usermanager.user.model.User;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.examinationboardmanagement.services.commands
 * @DATE : 06/22/2025
 */
@Data
public class CreateEBMExaminationBoardMeeting {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Title should be provided")
    private String Title;

    @NotBlank(message = "Meeting date should be provided")
    private LocalDateTime meetingDateTime;

    @NotBlank(message = "Meeting place should be provided")
    private String location;

    @NotBlank(message = "Meeting agenda should be provided")
    private String agenda;

    @NotBlank(message = "Chairperson should be provided")
    private Long chairpeson;

    @Enumerated(EnumType.STRING)
    private MeetingStatus status;

    @NotBlank(message = "Meeting minutes should be provided")
    private String minutes;
}
