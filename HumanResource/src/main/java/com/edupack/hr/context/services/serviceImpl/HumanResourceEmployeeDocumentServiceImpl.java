package com.edupack.hr.context.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.hr.context.models.HumanResourceEmployee;
import com.edupack.hr.context.models.HumanResourceEmployeeBank;
import com.edupack.hr.context.models.HumanResourceEmployeeDocument;
import com.edupack.hr.context.repositories.HumanResourceEmployeeDocumentRepository;
import com.edupack.hr.context.services.Create.CreateDocument;
import com.edupack.hr.context.services.HumanResourceEmployeeDocumentService;
import com.edupack.hr.context.services.HumanResourceEmployeeService;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

import java.util.Collection;

import static com.edupack.commons.validations.Validations.validate;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.context.com.edupack.projects.services.serviceImpl
 * @Date 15/11/2022
 */
@Slf4j
@Service
public class HumanResourceEmployeeDocumentServiceImpl extends DomainServiceImpl<HumanResourceEmployeeDocument, CreateDocument, CreateDocument> 
implements HumanResourceEmployeeDocumentService {
    /* Created by knowhow on 15/11/2022 */
    
    private final HumanResourceEmployeeDocumentRepository humanResourceEmployeeDocumentRepository;
    private final HumanResourceEmployeeService humanResourceEmployeeService;

    public HumanResourceEmployeeDocumentServiceImpl(HumanResourceEmployeeDocumentRepository humanResourceEmployeeDocumentRepository, HumanResourceEmployeeService humanResourceEmployeeService) {
        super(humanResourceEmployeeDocumentRepository);
        this.humanResourceEmployeeDocumentRepository = humanResourceEmployeeDocumentRepository;
        this.humanResourceEmployeeService = humanResourceEmployeeService;
    }

    @Override
    public HumanResourceEmployeeDocument create(CreateDocument createDocument) {
        try {
            validate(createDocument);
            val employee = humanResourceEmployeeService.findById(createDocument.getEmployee());
//            if(humanResourceEmployeeDocumentRepository.existsByAccountNameAndAcountNumber(createDocument.getAccount_name(), createDocument.getAccount_number())){
//                throw new InvalidRequestException("Employee Bank details already exits");
//            }
            val employee_document = HumanResourceEmployeeDocument.fromCommand(createDocument);
            employee_document.setEmployee(employee);
            return humanResourceEmployeeDocumentRepository.save(employee_document);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    public HumanResourceEmployeeDocument update(CreateDocument updateQualifications) {
        try {
            validate(updateQualifications);
/*
            if(humanResourceEmployeeDocumentRepository.exitsByNameAndIdIsNot(updateQualifications.getAccount_number(), updateQualifications.getId())){
                throw new InvalidRequestException("Bank account already exits");
            }
*/
            val document = findById(updateQualifications.getId());
            document.update(updateQualifications);
            return humanResourceEmployeeDocumentRepository.save(document);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error updating record");
        }
    }

    @Override
    protected Class<HumanResourceEmployeeDocument> getEntityClass() {
        return null;
    }

    @Override
    public Collection<HumanResourceEmployeeDocument> findByEmployee(HumanResourceEmployee employee) {
       return  humanResourceEmployeeDocumentRepository.findAllByEmployee(employee);
//               .orElseThrow(() -> new RecordNotFoundException("Employee record was not found"));

    }
}
 