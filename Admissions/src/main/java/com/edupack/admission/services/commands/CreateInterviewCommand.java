package com.edupack.admission.services.commands;

import lombok.Data;

@Data
public class CreateInterviewCommand {

    /** Applicant id, application code or "first last" name. */
    private String applicantId;

    /** ISO date/time, yyyy-MM-dd or dd/MM/yyyy. */
    private String date;

    private String interviewer;

    private String location;
}
