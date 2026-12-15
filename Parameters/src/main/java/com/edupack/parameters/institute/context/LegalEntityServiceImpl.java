package com.edupack.parameters.institute.context;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class LegalEntityServiceImpl
        extends DomainServiceImpl<LegalEntity, CreateLegalEntityCommand, UpdateLegalEntityCommand>
        implements LegalEntityService {

    private final LegalEntityRepository legalEntityRepository;

    public LegalEntityServiceImpl(LegalEntityRepository legalEntityRepository) {
        super(legalEntityRepository);
        this.legalEntityRepository = legalEntityRepository;
    }

    @Override
    @Transactional
    public LegalEntity create(CreateLegalEntityCommand command) {
        legalEntityRepository.findByRegistrationNumber(command.getRegistrationNumber())
                .ifPresent(existing -> {
                    throw new InvalidRequestException(
                            "A legal entity with this registration number already exists");
                });

        LegalEntity entity = LegalEntity.fromCommand(command);
        LegalEntity saved = legalEntityRepository.save(entity);
        log.debug("### Legal entity created successfully");
        return saved;
    }

    @Override
    @Transactional
    public LegalEntity update(UpdateLegalEntityCommand command) {
        legalEntityRepository.findByRegistrationNumber(command.getRegistrationNumber())
                .filter(existing -> !existing.getId().equals(command.getId()))
                .ifPresent(existing -> {
                    throw new InvalidRequestException(
                            "A legal entity with this registration number already exists");
                });

        LegalEntity entity = findById(command.getId());
        entity.update(command);
        LegalEntity saved = legalEntityRepository.save(entity);
        log.debug("### Legal entity updated successfully");
        return saved;
    }

    @Override
    @Transactional
    public LegalEntity attachDocument(Long id, String originalFileName, String storedFileName, String documentUrl) {
        LegalEntity entity = findById(id);
        entity.attachDocument(originalFileName, storedFileName, documentUrl);
        return legalEntityRepository.save(entity);
    }

    @Override
    protected Class<LegalEntity> getEntityClass() {
        return LegalEntity.class;
    }
}
