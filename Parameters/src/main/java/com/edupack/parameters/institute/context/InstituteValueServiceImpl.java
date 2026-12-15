package com.edupack.parameters.institute.context;

import com.edupack.commons.service.DomainServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class InstituteValueServiceImpl
        extends DomainServiceImpl<InstituteValue, CreateInstituteValueCommand, UpdateInstituteValueCommand>
        implements InstituteValueService {

    private final InstituteValueRepository instituteValueRepository;

    public InstituteValueServiceImpl(InstituteValueRepository instituteValueRepository) {
        super(instituteValueRepository);
        this.instituteValueRepository = instituteValueRepository;
    }

    @Override
    @Transactional
    public InstituteValue create(CreateInstituteValueCommand command) {
        return instituteValueRepository.save(InstituteValue.fromCommand(command));
    }

    @Override
    @Transactional
    public InstituteValue update(UpdateInstituteValueCommand command) {
        InstituteValue entity = findById(command.getId());
        entity.update(command);
        return instituteValueRepository.save(entity);
    }

    @Override
    protected Class<InstituteValue> getEntityClass() {
        return InstituteValue.class;
    }
}
