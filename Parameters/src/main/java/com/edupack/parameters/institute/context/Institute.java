package com.edupack.parameters.institute.context;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.parameters.institute.enums.SchoolType;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import jakarta.persistence.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.parameters.institute.context
 * @Date 9/11/2022
 */
@Entity
@Getter
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Institute extends BaseEntity {
    /* Created by knowhow on 9/11/2022 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false)
    private String name;

    private String telephone;

    private String email;

    @Enumerated(EnumType.STRING)
    private SchoolType type;

    @Column(nullable = false)
    private String moto;

    @Column(nullable = false)
    private String vision;

    public static Institute fromCommand(CreateInstituteCommand createInstituteCommand) {


        if (createInstituteCommand == null) {
            return null;
        }
        Institute institute = new Institute();
        institute.update(createInstituteCommand);
        return institute;
    }

    public void update(CreateInstituteCommand createInstituteCommand) {
        this.name = createInstituteCommand.getName();
        this.type = createInstituteCommand.getType();
        this.email = createInstituteCommand.getEmail();
        this.telephone = createInstituteCommand.getTelephone();
        this.moto = createInstituteCommand.getMoto();
        this.vision = createInstituteCommand.getVision();
    }
}
 