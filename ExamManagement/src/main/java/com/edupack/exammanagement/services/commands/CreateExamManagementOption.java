package com.edupack.exammanagement.services.commands;

import com.edupack.exammanagement.Models.ExamManagementQuestion;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Data;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.exammanagement.services.commands
 * @DATE : 06/25/2025
 */
@Data
public class CreateExamManagementOption {
    @JsonIgnore
    private Long id;


    private String optionText;


    private boolean isCorrect;


    private Long question;
}
