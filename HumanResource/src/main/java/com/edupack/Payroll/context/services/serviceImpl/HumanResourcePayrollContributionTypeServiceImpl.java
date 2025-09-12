//package com.edupack.Payroll.context.services.serviceImpl;
//
////import com.edupack.Payroll.context.Models.HumanResourcePayrollContributionType;
//import com.edupack.Payroll.context.Repositories.HumanResourcePayrollContributionTypeRepository;
//import com.edupack.Payroll.context.services.HumanResourcePayrollContributionTypeService;
//import com.edupack.Payroll.context.services.commands.CreateContributionType;
//import com.edupack.Payroll.context.services.commands.CreateDeductionType;
//import com.edupack.commons.exceptions.InvalidRequestException;
//import com.edupack.commons.service.DomainServiceImpl;
//import lombok.val;
//import org.springframework.stereotype.Service;
//
///**
// * @Author : Knowleldge Kwaramba
// * @Project : edupack-backend
// * @Package : com.edupack.Payroll.context.services.serviceImpl
// * @DATE : 01/23/2025
// */
//@Service
//public class HumanResourcePayrollContributionTypeServiceImpl extends DomainServiceImpl<HumanResourcePayrollContributionType, CreateContributionType, CreateContributionType> implements
//        HumanResourcePayrollContributionTypeService {
//    private final HumanResourcePayrollContributionTypeRepository humanResourcePayrollContributionTypeRepository;
//
//    public HumanResourcePayrollContributionTypeServiceImpl(HumanResourcePayrollContributionTypeRepository humanResourcePayrollContributionTypeRepository) {
//        super(humanResourcePayrollContributionTypeRepository);
//        this.humanResourcePayrollContributionTypeRepository = humanResourcePayrollContributionTypeRepository;
//    }
//
//    @Override
//    protected Class<HumanResourcePayrollContributionType> getEntityClass() {
//        return null;
//    }
//
//    @Override
//    public HumanResourcePayrollContributionType create(CreateContributionType createContributionType) {
//        try{
//            if(humanResourcePayrollContributionTypeRepository.existsByContributionName(createContributionType.getContributionName())){
//                throw new InvalidRequestException("Contribution name already exists");
//            }
//            val deductionType = HumanResourcePayrollContributionType.fromCommand(createContributionType);
//            return humanResourcePayrollContributionTypeRepository.save(deductionType);
//        }catch (RuntimeException e){
//            throw new RuntimeException(e);
//        }
//    }
//
//    @Override
//    public HumanResourcePayrollContributionType update(CreateContributionType createContributionType) {
//        try{
//            if(humanResourcePayrollContributionTypeRepository.existsByContributionNameAndIdIsNot(createContributionType.getContributionName(), createContributionType.getId())){
//                throw new InvalidRequestException("Contribution name already exists");
//            }
//            val deductionType = findById(createContributionType.getId());
//            return humanResourcePayrollContributionTypeRepository.save(deductionType);
//        }catch (RuntimeException e){
//            throw new RuntimeException(e);
//        }
//    }
//}
