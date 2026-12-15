package com.edupack.admission.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

@Data
public class CreateProgramQuota {

    @JsonIgnore
    private Long id;

    private Long programId;

    private Long sessionId;

    private Integer totalSeats;

    private Integer reservedSeats;

    private Integer waitlistLimit;

    private Integer currentAdmittedCount;
}
