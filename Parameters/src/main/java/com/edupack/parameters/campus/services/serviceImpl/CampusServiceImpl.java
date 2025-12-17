package com.edupack.parameters.campus.services.serviceImpl; // Package serviceImpl

import com.edupack.parameters.campus.Models.Campus;
import com.edupack.parameters.campus.Repositories.CampusRepository;
import com.edupack.parameters.campus.services.CampusService;
import com.edupack.parameters.campus.services.commands.CreateCampusCommand;
import com.edupack.parameters.institute.context.Institute;
// import com.edupack.parameters.institute.context.InstituteRepository; // Assuming this exists or using simple lookup
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CampusServiceImpl implements CampusService {

    private final CampusRepository campusRepository;
    // private final InstituteRepository instituteRepository; // Need to verify if
    // this is available

    @Override
    public List<Campus> findAll() {
        return campusRepository.findAll();
    }

    @Override
    public Campus create(CreateCampusCommand command) {
        Campus campus = Campus.fromCommand(command);
        // Link institute if needed:
        // if(command.getInstituteId() != null) { ... }
        return campusRepository.save(campus);
    }
}
