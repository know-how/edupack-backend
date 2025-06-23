package com.edupack.examinationboardmanagement.services.serviceImpl;

import com.edupack.admission.Repositories.AdmissionStudentRepository;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.examinationboardmanagement.Models.EBMAppeal;
import com.edupack.examinationboardmanagement.Models.EBMBoardDecision;
import com.edupack.examinationboardmanagement.Repositories.EBMAppealRepository;
import com.edupack.examinationboardmanagement.Repositories.EBMBoardDecisionRepository;
import com.edupack.examinationboardmanagement.services.EBMAppealService;
import com.edupack.examinationboardmanagement.services.commands.CreateEBMAppeal;
import jakarta.persistence.EntityNotFoundException;
import lombok.val;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.examinationboardmanagement.services.serviceImpl
 * @DATE : 06/22/2025
 */
public class EBMAppealServiceImpl extends DomainServiceImpl<EBMAppeal, CreateEBMAppeal,CreateEBMAppeal> implements EBMAppealService {
    private final EBMAppealRepository ebmAppealRepository;
    private final AdmissionStudentRepository  admissionStudentRepository;
    private final EBMBoardDecisionRepository ebmBoardDecisionRepository;

    public EBMAppealServiceImpl(EBMAppealRepository ebmAppealRepository, AdmissionStudentRepository admissionStudentRepository, EBMBoardDecisionRepository ebmBoardDecisionRepository) {
        super(ebmAppealRepository);
        this.ebmAppealRepository = ebmAppealRepository;
        this.admissionStudentRepository = admissionStudentRepository;
        this.ebmBoardDecisionRepository = ebmBoardDecisionRepository;
    }

    @Override
    public EBMAppeal create(CreateEBMAppeal createEBMAppeal) {
        try{
            val student = admissionStudentRepository.findById(createEBMAppeal.getStudent())
                    .orElseThrow(()->new RecordNotFoundException("Admission student not found"));
            val boardDecision = ebmBoardDecisionRepository.findById(createEBMAppeal.getOriginaBoardDecision())
                    .orElseThrow(()->new RecordNotFoundException("Board decision not found"));
            val ebmAppeal = EBMAppeal.fromCommand(createEBMAppeal);
            ebmAppeal.setStudent(student);
            ebmAppeal.setOriginaBoardDecision(boardDecision);
            return ebmAppealRepository.save(ebmAppeal);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public EBMAppeal update(CreateEBMAppeal createEBMAppeal) {
        try{
            val student = admissionStudentRepository.findById(createEBMAppeal.getStudent())
                    .orElseThrow(()->new RecordNotFoundException("Admission student not found"));
            val boardDecision = ebmBoardDecisionRepository.findById(createEBMAppeal.getOriginaBoardDecision())
                    .orElseThrow(()->new RecordNotFoundException("Board decision not found"));
            val ebmAppeal = findById(createEBMAppeal.getId());
            ebmAppeal.setStudent(student);
            ebmAppeal.setOriginaBoardDecision(boardDecision);
            return ebmAppealRepository.save(ebmAppeal);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    protected Class<EBMAppeal> getEntityClass() {
        return null;
    }
}
