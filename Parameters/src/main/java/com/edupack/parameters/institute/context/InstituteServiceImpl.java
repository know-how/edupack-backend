package com.edupack.parameters.institute.context;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

//import static com.edupack.commons.validations.Validations.validate;
@Service
@Slf4j
public class InstituteServiceImpl extends DomainServiceImpl<Institute,CreateInstituteCommand,UpdateInstituteCommand> implements InstituteService{

    private final InstituteRepository instituteRepository;

    public InstituteServiceImpl(InstituteRepository instituteRepository) {
        super(instituteRepository);
        this.instituteRepository = instituteRepository;
    }


    @Override
    public Institute create(CreateInstituteCommand createDto) {

//        validate(createDto);

        val instituteExists = instituteRepository.existsByNameAndEmail(createDto.getName(),createDto.getEmail());

        if(instituteExists){
            throw new InvalidRequestException("A school with the same details already exists");
        }

        val institute = Institute.fromCommand(createDto);

        val persistedInstitute = instituteRepository.save(institute);

        log.debug("### School created successfully");

        return persistedInstitute;
    }

    @Override
    public Institute update(UpdateInstituteCommand updateDto) {

//        validate(updateDto);

        instituteRepository.findByEmail(updateDto.getEmail())
                .filter(institute -> institute.getId() != updateDto.getId())
                .ifPresent(edupackAccount -> {
                    throw new InvalidRequestException("School with the same details already exist");
                });

        val institute = findById(updateDto.getId());

        institute.update(updateDto);

        val persistedInstituteAccount = instituteRepository.save(institute);

        log.debug("### School updated successfully");

        return persistedInstituteAccount;
    }


    @Override
    protected Class<Institute> getEntityClass() {
        return Institute.class;
    }
}
