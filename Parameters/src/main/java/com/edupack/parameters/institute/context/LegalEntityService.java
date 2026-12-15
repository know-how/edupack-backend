package com.edupack.parameters.institute.context;

import com.edupack.commons.service.DomainService;

public interface LegalEntityService extends DomainService<LegalEntity, CreateLegalEntityCommand, UpdateLegalEntityCommand> {

    LegalEntity attachDocument(Long id, String originalFileName, String storedFileName, String documentUrl);
}
