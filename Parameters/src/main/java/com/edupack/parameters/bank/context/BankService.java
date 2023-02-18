package com.edupack.parameters.bank.context;

import com.edupack.commons.service.DomainService;
import org.springframework.stereotype.Service;

/**
 * @author Knowledge Kwaramba
 * @created 24/09/2022 - 08:54
 * @project edupack-gateway
 */
@Service
public interface BankService extends DomainService<Bank,
        BankCommand, BankCommand> {

    Bank findByCode(String bankCode);

}


