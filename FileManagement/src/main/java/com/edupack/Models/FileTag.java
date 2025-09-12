package com.edupack.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.services.commands.CreateFileTag;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Set;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Models
 * @DATE : 06/25/2025
 */
@Entity
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class FileTag extends BaseEntity {

    private String name; // e.g., "Confidential", "Academic Year 2024", "Research"

    @ManyToMany(mappedBy = "tags", fetch = FetchType.LAZY)
    private Set<FileMetadata> files;

    public static FileTag fromCommand(CreateFileTag createFileTag) {
        if (createFileTag == null){
            return null;
        }

        FileTag fileTag = new FileTag();
        fileTag.update(createFileTag);

        return fileTag;
    }

    public void update(CreateFileTag createFileTag) {
        this.setName(createFileTag.getName());
    }
}
