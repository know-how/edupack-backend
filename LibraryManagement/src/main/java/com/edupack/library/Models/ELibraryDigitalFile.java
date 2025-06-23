package com.edupack.library.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.library.services.commands.CreateDigitalFile;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.library.Models
 * @DATE : 06/16/2025
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class ELibraryDigitalFile extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "book_id")
    private LibraryBook book;

    @Column(nullable = false)
    private String format;

    @Column(nullable = false)
    private String fileUrl;

    private double fileSizeInMb;

    public static ELibraryDigitalFile fromCommand(CreateDigitalFile command) {
        if (command == null) {
            return null;
        }
        ELibraryDigitalFile file = new ELibraryDigitalFile();
        file.update(command);
        return file;
    }

    public void update(CreateDigitalFile command) {
        this.setFormat(command.getFormat());
        this.setFileUrl(command.getFileUrl());
        this.setFileSizeInMb(command.getFileSizeInMb());
    }
}
