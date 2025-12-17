package com.edupack.parameters.campus.services; // Package services

import com.edupack.parameters.campus.Models.Campus;
import com.edupack.parameters.campus.services.commands.CreateCampusCommand;
import java.util.List;

public interface CampusService {
    List<Campus> findAll();

    Campus create(CreateCampusCommand command);
}
