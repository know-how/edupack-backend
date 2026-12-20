package com.edupack.Recruitment.context.services;

import com.edupack.Recruitment.context.Models.SelectionScheme;
import com.edupack.Recruitment.context.services.commands.SaveSelectionSchemeCommand;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface SelectionSchemeService {

    List<SelectionScheme> findAll();

    Page<SelectionScheme> findAll(Pageable pageable, String searchQuery);

    SelectionScheme findById(Long id);

    SelectionScheme create(SaveSelectionSchemeCommand command);

    SelectionScheme update(Long id, SaveSelectionSchemeCommand command);

    SelectionScheme setActive(Long id, boolean active);

    void softDelete(Long id);
}
