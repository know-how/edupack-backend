package com.edupack.services;

import com.edupack.Models.FileTag;
import com.edupack.commons.service.DomainService;
import com.edupack.services.commands.CreateFileTag;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.services
 * @DATE : 08/24/2025
 */
public interface FileTagService extends DomainService<FileTag, CreateFileTag,CreateFileTag> {
}
