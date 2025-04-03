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

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(unique = true, nullable = false)
    private String name;

    public static Country fromCommand(CreateCountryCommand createDto) {

        if (createDto == null) {
            return null;
        }
        Country country = new Country();
        country.setName(createDto.getName());
        return country;
    }

    public void update(CreateCountryCommand createCountryCommand){

        this.name = createCountryCommand.getName();

    }

}
