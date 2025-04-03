package com.edupack.financial.Model;

import com.edupack.admission.Models.AdmissionProgram;
import com.edupack.commons.jpa.Models.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import java.util.List;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.financial.Model
 * @Date 25/7/2023
 */
@Entity
@Getter
@Setter
public class FinancialFee extends BaseEntity {
    /* Created by knowhow on 25/7/2023 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @OneToOne
    private AdmissionProgram program;

    @OneToMany
    private List<FinancialTarrif> tarrif;
}
 