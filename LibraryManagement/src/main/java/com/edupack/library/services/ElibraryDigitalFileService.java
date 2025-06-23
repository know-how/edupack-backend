package com.edupack.library.services;

import com.edupack.commons.service.DomainService;
import com.edupack.library.Models.ELibraryDigitalFile;
import com.edupack.library.services.commands.CreateDigitalFile;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.library.services
 * @DATE : 06/19/2025
 */
public interface ElibraryDigitalFileService extends DomainService<ELibraryDigitalFile, CreateDigitalFile,CreateDigitalFile> {
}
