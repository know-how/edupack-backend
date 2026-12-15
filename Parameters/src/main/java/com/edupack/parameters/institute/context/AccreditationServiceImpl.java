package com.edupack.parameters.institute.context;

import com.edupack.commons.service.DomainServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class AccreditationServiceImpl
        extends DomainServiceImpl<Accreditation, CreateAccreditationCommand, UpdateAccreditationCommand>
        implements AccreditationService {

    private final AccreditationRepository accreditationRepository;

    public AccreditationServiceImpl(AccreditationRepository accreditationRepository) {
        super(accreditationRepository);
        this.accreditationRepository = accreditationRepository;
    }

    @Override
    @Transactional
    public Accreditation create(CreateAccreditationCommand command) {
        Accreditation saved = accreditationRepository.save(Accreditation.fromCommand(command));
        log.debug("### Accreditation created successfully");
        return saved;
    }

    @Override
    @Transactional
    public Accreditation update(UpdateAccreditationCommand command) {
        Accreditation entity = findById(command.getId());
        entity.update(command);
        Accreditation saved = accreditationRepository.save(entity);
        log.debug("### Accreditation updated successfully");
        return saved;
    }

    @Override
    @Transactional
    public Accreditation attachDocument(Long id, String originalFileName, String storedFileName, String attachmentUrl) {
        Accreditation entity = findById(id);
        entity.attachDocument(originalFileName, storedFileName, attachmentUrl);
        return accreditationRepository.save(entity);
    }

    @Override
    protected Class<Accreditation> getEntityClass() {
        return Accreditation.class;
    }
}
