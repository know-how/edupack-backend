package com.edupack.parameters.country.context;

import com.edupack.commons.jpa.Models.BaseEntity;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;

@Getter
@Setter
@Entity
@EqualsAndHashCode(callSuper = true)
@EntityListeners(AuditingEntityListener.class)
public class Country extends BaseEntity {



    @Column(unique = true, nullable = false)
    private String name;

    @Column(length = 2)
    private String code;

    public static Country fromCommand(CreateCountryCommand createDto) {

        if (createDto == null) {
            return null;
        }
        Country country = new Country();
        country.setName(createDto.getName());
        country.setCode(createDto.getCode());
        return country;
    }

    public void update(CreateCountryCommand createCountryCommand){

        this.name = createCountryCommand.getName();
        this.code = createCountryCommand.getCode();

    }

}
