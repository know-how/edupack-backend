package com.edupack.parameters.institute.context;

import com.edupack.commons.service.DomainService;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.parameters.institute.context
 * @Date 9/11/2022
 */

@Service
public interface InstituteService extends DomainService<Institute,CreateInstituteCommand,UpdateInstituteCommand> {
    /* Created by knowhow on 9/11/2022 */
}
 