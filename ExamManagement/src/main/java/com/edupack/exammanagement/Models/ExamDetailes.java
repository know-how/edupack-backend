package com.edupack.exammanagement.Models;

import com.edupack.commons.jpa.Models.BaseEntity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.Date;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.exammanagement.Models
 * @Date 23/7/2023
 */
public class ExamDetailes extends BaseEntity {
    /* Created by knowhow on 23/7/2023 */

    private String code;
//    private ;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDate date;
}
 