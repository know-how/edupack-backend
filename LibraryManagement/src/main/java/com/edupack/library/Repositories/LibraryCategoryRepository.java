package com.edupack.library.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.library.Models.LibraryCategory;
import org.springframework.stereotype.Repository;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.library.Repositories
 * @DATE : 06/17/2025
 */
@Repository
public interface LibraryCategoryRepository extends BaseDao<LibraryCategory> {
    boolean existsByName(String name);
    boolean existsByNameAndIdIsNot(String name, Long id);
}
