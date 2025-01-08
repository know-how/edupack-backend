package com.edupack.admission.Models;

import com.edupack.Model.AbstractEntity;

import jakarta.persistence.Entity;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.com.edupack.projects.Models
 * @Date 6/11/2022
 */
@Entity
public class CompanyDetail extends AbstractEntity {
    /* Created by knowhow on 6/11/2022 */
    private String organization_name;
    private String organization_code;
    private String organization_address;
    private String organization_telephone;
    private String organization_email;
}
 