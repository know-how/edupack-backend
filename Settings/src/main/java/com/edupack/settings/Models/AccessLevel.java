package com.edupack.settings.Models;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.com.edupack.projects.Models
 * @Date 6/11/2022
 */
@Entity
public class AccessLevel extends BaseEntity {
    /* Created by knowhow on 6/11/2022 */
    private String module;
    private String mode;

    @OneToMany
    @JoinColumn(name = "user_id")
    private User user;

    @Id
    private Long id;

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }
}
 