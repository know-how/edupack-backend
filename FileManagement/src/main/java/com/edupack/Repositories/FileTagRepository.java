package com.edupack.Repositories;

import com.edupack.Models.FileTag;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Repositories
 * @DATE : 08/24/2025
 */
@Repository
public interface FileTagRepository extends BaseDao<FileTag> {
    boolean existsByName(String name);
    boolean existsByNameAndIdIsNot(String name, Long id);
}
