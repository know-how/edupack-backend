package com.edupack.parameters.institute.context;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.LinkedHashMap;
import java.util.Map;

@Entity
@Getter
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InstituteValue extends BaseEntity {

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 2000)
    private String description;

    @Column(name = "institute_id")
    private Long instituteId;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "institute_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Institute institute;

    @JsonProperty("institute")
    public Map<String, Object> instituteSummary() {
        if (institute == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", institute.getId());
        map.put("name", institute.getName());
        map.put("email", institute.getEmail());
        map.put("telephone", institute.getTelephone());
        map.put("type", institute.getType());
        map.put("label", institute.getName());
        return map;
    }

    public static InstituteValue fromCommand(CreateInstituteValueCommand command) {
        if (command == null) {
            return null;
        }
        InstituteValue value = new InstituteValue();
        value.update(command);
        return value;
    }

    public void update(CreateInstituteValueCommand command) {
        this.title = command.getTitle();
        this.description = command.getDescription();
        this.instituteId = command.getInstituteId();
    }
}
