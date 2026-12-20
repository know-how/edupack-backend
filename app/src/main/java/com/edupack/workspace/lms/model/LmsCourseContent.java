package com.edupack.workspace.lms.model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "lms_course_content")
public class LmsCourseContent extends BaseEntity {
    @Column(name = "course_id", nullable = false)
    private Long courseId;
    @Column(name = "lecturer_id")
    private Long lecturerId;
    private String title;
    @Column(name = "content_type")
    private String contentType = "DOCUMENT";
    private String description;
    @Column(name = "file_url")
    private String fileUrl;
    @Column(name = "external_url")
    private String externalUrl;
    private Boolean published = true;
    @Column(name = "published_date")
    private LocalDate publishedDate;
}
