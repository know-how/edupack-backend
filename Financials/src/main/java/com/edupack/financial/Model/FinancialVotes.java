package com.edupack.financial.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.Hr.context.Models.HumanResourceDepartment;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.financial.Model
 * @Date 12/11/2022
 */
@Entity
@Getter
@Setter
public class FinancialVotes extends BaseEntity {
    /* Created by knowhow on 12/11/2022 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique=true, nullable = false)
    private String vote_code;

    private String promun_vote_code;

//    @DefaultValue("active")
    private String status;

    @ManyToOne
    @JoinColumn(name = "department_id")
    private HumanResourceDepartment humanResourceDepartment;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private FinancialCategory category;

    private String description;
}
 