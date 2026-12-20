package com.edupack.curriculummanagement.Models;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.util.LinkedHashMap;
import java.util.Map;

@Getter
@Setter
@Entity
public class CurriculumClass extends BaseEntity {

    private String name;

    @ManyToOne
    private CurriculumCourse course;

    private Long academicYearId;

    private Long semesterId;

    @Column(name = "instructor_id")
    private Long instructorId;

    private Integer capacity;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "instructor_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private HumanResourceEmployee instructor;

    @JsonProperty("instructor")
    public Map<String, Object> instructorSummary() {
        if (instructor == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", instructor.getId());
        String name = ((instructor.getFirstname() == null ? "" : instructor.getFirstname()) + " "
                + (instructor.getLastname() == null ? "" : instructor.getLastname())).trim();
        map.put("name", name);
        map.put("email", instructor.getEmail());
        map.put("code", instructor.getEcnumber() == null ? null : String.valueOf(instructor.getEcnumber()));
        map.put("label", name + (instructor.getEcnumber() == null ? "" : " (" + instructor.getEcnumber() + ")"));
        return map;
    }
}
