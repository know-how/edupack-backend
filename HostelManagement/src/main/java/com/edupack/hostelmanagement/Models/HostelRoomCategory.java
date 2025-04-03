package com.edupack.hostelmanagement.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.hostelmanagement.services.commands.CreateHostelRoomCategory;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hostelmanagement.Models
 * @Date 28/7/2023
 */
@Entity
@Getter
@Setter
public class HostelRoomCategory extends BaseEntity {
    /* Created by knowhow on 28/7/2023 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String category;
    private String description;

    public static HostelRoomCategory fromCommand(CreateHostelRoomCategory createHostelRoomCategory){
        if(createHostelRoomCategory == null){
            return null;
        }

        HostelRoomCategory hostelRoomCategory = new HostelRoomCategory();
        hostelRoomCategory.update(createHostelRoomCategory);
        return hostelRoomCategory;
    }

    public void update(CreateHostelRoomCategory updateRoomCategory){
        this.setDescription(updateRoomCategory.getDescription());
        this.setCategory(updateRoomCategory.getCategory());
    }
}
 