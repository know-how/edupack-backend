package com.edupack.parameters.institute.context;

import com.edupack.commons.service.DomainService;

public interface AccreditationService
        extends DomainService<Accreditation, CreateAccreditationCommand, UpdateAccreditationCommand> {

    Accreditation attachDocument(Long id, String originalFileName, String storedFileName, String attachmentUrl);
}
