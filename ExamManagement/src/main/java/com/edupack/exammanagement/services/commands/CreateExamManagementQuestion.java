package com.edupack.exammanagement.services.commands;

import com.edupack.exammanagement.Models.enums.QuestionType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.exammanagement.services.commands
 * @DATE : 06/25/2025
 */
@Data
public class CreateExamManagementQuestion {
    @JsonIgnore
    private Long id;

    private String questionText;

    @Enumerated(EnumType.STRING)
    private QuestionType questionType; // MULTIPLE_CHOICE, TRUE_FALSE, SHORT_ANSWER

    private Integer marks;

    private Long exam;
}
