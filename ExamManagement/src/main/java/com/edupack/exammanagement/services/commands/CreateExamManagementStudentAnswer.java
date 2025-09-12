package com.edupack.exammanagement.services.commands;

import com.edupack.exammanagement.Models.ExamManagementExamAttempt;
import com.edupack.exammanagement.Models.ExamManagementOption;
import com.edupack.exammanagement.Models.ExamManagementQuestion;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.exammanagement.services.commands
 * @DATE : 06/25/2025
 */
@Data
public class CreateExamManagementStudentAnswer {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Attempt should be provide")
    private Long examAttempt;

    @NotBlank(message = "Exam Question should be provide")
    private Long question;


    private Long selectedOption; // For Multiple Choice Questions

    private String answerText; // For Short Answer/True-False questions

    private Boolean isCorrect; // Nullable, determined after grading

//    @NotBlank(message = "Mark awarded should be provide")
    private Integer marksAwarded; // Nullable, determined after grading
}
