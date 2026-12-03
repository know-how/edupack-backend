package com.edupack.parameters.campus.services; // Package services

import com.edupack.parameters.campus.Models.Campus;
import com.edupack.parameters.campus.services.commands.CreateCampusCommand;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface CampusService {
    List<Campus> findAll();

    Page<Campus> findAll(Pageable pageable, String searchQuery);

    Campus findById(Long id);

    Campus create(CreateCampusCommand command);

    Campus update(Long id, CreateCampusCommand command);

    void delete(Long id);
}
