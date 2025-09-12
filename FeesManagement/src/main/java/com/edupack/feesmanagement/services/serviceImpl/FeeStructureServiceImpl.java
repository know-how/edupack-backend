package com.edupack.feesmanagement.services.serviceImpl;

import com.edupack.admission.Repositories.AdmissionAcademicYearRepository;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.curriculummanagement.Repositories.CurriculumProgramRepository;
import com.edupack.feesmanagement.Models.FeeStructure;
import com.edupack.feesmanagement.Repositories.FeeStructureRepository;
import com.edupack.feesmanagement.services.FeeStructureService;
import com.edupack.feesmanagement.services.commands.CreateFeeStructure;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.feesmanagement.services.serviceImpl
 * @DATE : 06/24/2025
 */
@Service
public class FeeStructureServiceImpl extends DomainServiceImpl<FeeStructure, CreateFeeStructure,CreateFeeStructure> implements FeeStructureService {
    private final FeeStructureRepository feeStructureRepository;
    private final CurriculumProgramRepository curriculumProgramRepository;
    private final AdmissionAcademicYearRepository admissionAcademicYearRepository;
    public FeeStructureServiceImpl(FeeStructureRepository feeStructureRepository, CurriculumProgramRepository curriculumProgramRepository, AdmissionAcademicYearRepository admissionAcademicYearRepository) {
        super(feeStructureRepository);
        this.feeStructureRepository = feeStructureRepository;
        this.curriculumProgramRepository = curriculumProgramRepository;
        this.admissionAcademicYearRepository = admissionAcademicYearRepository;
    }

    @Override
    protected Class<FeeStructure> getEntityClass() {
        return null;
    }

    @Override
    public FeeStructure create(CreateFeeStructure createFeeStructure) {
        try{
            if (feeStructureRepository.existsByNameAndAdmissionAcademicYear_Id(createFeeStructure.getName(), createFeeStructure.getAdmissionAcademicYear())){
                throw new InvalidRequestException("Fee structure already exists");
            }
            val program = curriculumProgramRepository.findById(createFeeStructure.getProgram())
                    .orElseThrow(()->new RecordNotFoundException("Program not found"));
            val academicYear = admissionAcademicYearRepository.findById(createFeeStructure.getAdmissionAcademicYear())
                    .orElseThrow(()->new RecordNotFoundException("Academic Year not found"));
            val feeStructure = FeeStructure.fromCommand(createFeeStructure);
            feeStructure.setProgram(program);
            feeStructure.setAdmissionAcademicYear(academicYear);
            return feeStructureRepository.save(feeStructure);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public FeeStructure update(CreateFeeStructure createFeeStructure) {
        try{
            if (feeStructureRepository.existsByNameAndAdmissionAcademicYear_Id(createFeeStructure.getName(), createFeeStructure.getAdmissionAcademicYear())){
                throw new InvalidRequestException("Fee structure already exists");
            }
            val program = curriculumProgramRepository.findById(createFeeStructure.getProgram())
                    .orElseThrow(()->new RecordNotFoundException("Program not found"));
            val academicYear = admissionAcademicYearRepository.findById(createFeeStructure.getAdmissionAcademicYear())
                    .orElseThrow(()->new RecordNotFoundException("Academic Year not found"));
            val feeStructure = findById(createFeeStructure.getId());
            feeStructure.setProgram(program);
            feeStructure.setAdmissionAcademicYear(academicYear);
            return feeStructureRepository.save(feeStructure);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}
