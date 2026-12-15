package com.edupack.parameters.institute.context;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InstituteValue extends BaseEntity {

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 2000)
    private String description;

    private Long instituteId;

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
