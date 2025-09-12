//package com.edupack.Payroll.context.services.serviceImpl;
//
//import com.edupack.Payroll.context.Models.HumanResourcePayrollDeductionType;
//import com.edupack.Payroll.context.Repositories.HumanResourcePayrollDeductionTypeRepository;
//import com.edupack.Payroll.context.services.HumanResourcePayrollDeductionTypeService;
//import com.edupack.Payroll.context.services.commands.CreateDeductionType;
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
//public class HumanResourcePayrollDeductionTypeServiceImpl extends DomainServiceImpl<HumanResourcePayrollDeductionType, CreateDeductionType,CreateDeductionType> implements
//        HumanResourcePayrollDeductionTypeService {
//    private final HumanResourcePayrollDeductionTypeRepository humanResourcePayrollDeductionTypeRepository;
//
//    public HumanResourcePayrollDeductionTypeServiceImpl(HumanResourcePayrollDeductionTypeRepository humanResourcePayrollDeductionTypeRepository) {
//        super(humanResourcePayrollDeductionTypeRepository);
//        this.humanResourcePayrollDeductionTypeRepository = humanResourcePayrollDeductionTypeRepository;
//    }
//
//    @Override
//    protected Class<HumanResourcePayrollDeductionType> getEntityClass() {
//        return null;
//    }
//
//    @Override
//    public HumanResourcePayrollDeductionType create(CreateDeductionType createDeductionType) {
//        try{
//            val deductionType = HumanResourcePayrollDeductionType.fromCommand(createDeductionType);
//            return humanResourcePayrollDeductionTypeRepository.save(deductionType);
//        } catch (RuntimeException e) {
//            throw new RuntimeException(e);
//        }
//    }
//
//    @Override
//    public HumanResourcePayrollDeductionType update(CreateDeductionType createDeductionType) {
//        try{
//            val deductionType = findById(createDeductionType.getId());
//            deductionType.update(createDeductionType);
//            return humanResourcePayrollDeductionTypeRepository.save(deductionType);
//        } catch (RuntimeException e) {
//            throw new RuntimeException(e);
//        }
//    }
//}
