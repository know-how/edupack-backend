package com.edupack.Recruitment.context.Repositories;

import com.edupack.Recruitment.context.Models.SelectionScheme;
import com.edupack.commons.jpa.BaseDao;

import java.util.List;
import java.util.Optional;

public interface SelectionSchemeRepository extends BaseDao<SelectionScheme> {

    List<SelectionScheme> findByDeletedFalseOrderByNameAsc();

    Optional<SelectionScheme> findByIdAndDeletedFalse(Long id);

    Optional<SelectionScheme> findFirstByNameIgnoreCaseAndDeletedFalse(String name);
}
