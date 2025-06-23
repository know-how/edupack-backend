package com.edupack.examinationboardmanagement.services.serviceImpl;

import com.edupack.admission.Repositories.AdmissionStudentRepository;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.examinationboardmanagement.Models.EBMExceptionalCircumstance;
import com.edupack.examinationboardmanagement.Repositories.EBMExceptionalCircumstanceRepository;
import com.edupack.examinationboardmanagement.services.EBMExceptionalCircumstanceService;
import com.edupack.examinationboardmanagement.services.commands.CreateEBMExceptionalCircumstance;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.examinationboardmanagement.services.serviceImpl
 * @DATE : 06/22/2025
 */
@Service
public class EBMExceptionalCircumstanceServiceImpl extends DomainServiceImpl<EBMExceptionalCircumstance,CreateEBMExceptionalCircumstance, CreateEBMExceptionalCircumstance> implements
        EBMExceptionalCircumstanceService {
    private final EBMExceptionalCircumstanceRepository ebmExceptionalCircumstanceRepository;
    private final AdmissionStudentRepository admissionStudentRepository;

    public EBMExceptionalCircumstanceServiceImpl(EBMExceptionalCircumstanceRepository ebmExceptionalCircumstanceRepository, AdmissionStudentRepository admissionStudentRepository) {
        super(ebmExceptionalCircumstanceRepository);
        this.ebmExceptionalCircumstanceRepository = ebmExceptionalCircumstanceRepository;
        this.admissionStudentRepository = admissionStudentRepository;
    }

    @Override
    protected Class<EBMExceptionalCircumstance> getEntityClass() {
        return null;
    }

    @Override
    public EBMExceptionalCircumstance create(CreateEBMExceptionalCircumstance createEBMExceptionalCircumstance) {
        try{
            val student = admissionStudentRepository.findById(createEBMExceptionalCircumstance.getStudent())
                    .orElseThrow(()->new RecordNotFoundException("Student not found"));
            val ebmExceptionalCircumstance = EBMExceptionalCircumstance.fromCommand(createEBMExceptionalCircumstance);
            ebmExceptionalCircumstance.setStudent(student);
            return ebmExceptionalCircumstanceRepository.save(ebmExceptionalCircumstance);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public EBMExceptionalCircumstance update(CreateEBMExceptionalCircumstance createEBMExceptionalCircumstance) {
        try{
            val student = admissionStudentRepository.findById(createEBMExceptionalCircumstance.getStudent())
                    .orElseThrow(()->new RecordNotFoundException("Student not found"));
            val ebmExceptionalCircumstance = findById(createEBMExceptionalCircumstance.getId());
            ebmExceptionalCircumstance.setStudent(student);
            return ebmExceptionalCircumstanceRepository.save(ebmExceptionalCircumstance);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}
