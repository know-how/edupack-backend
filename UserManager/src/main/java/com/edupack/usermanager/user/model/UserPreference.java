package com.edupack.usermanager.user.model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(
        name = "user_preferences",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_user_preferences_user_category_key",
                        columnNames = {"user_id", "category", "pref_key"}
                )
        }
)
public class UserPreference extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 64)
    private String category;

    @Column(name = "pref_key", nullable = false, length = 128)
    private String prefKey;

    @Column(name = "pref_value", columnDefinition = "text")
    private String prefValue;
}
