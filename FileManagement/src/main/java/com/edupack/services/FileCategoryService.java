package com.edupack.services;

import com.edupack.Models.FileCategory;
import com.edupack.commons.service.DomainService;
import com.edupack.services.commands.CreateFileCategory;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.services
 * @DATE : 08/24/2025
 */
public interface FileCategoryService extends DomainService<FileCategory, CreateFileCategory,CreateFileCategory> {
}
