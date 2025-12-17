package com.edupack.EmployeeEngagement.context.services.serviceImpl;

import com.edupack.EmployeeEngagement.context.Models.HumanResourceEngagementSection;
import com.edupack.EmployeeEngagement.context.Repositories.HumanResourceEngagementSectionRepository;
import com.edupack.EmployeeEngagement.context.services.HumanResourceEngagementSectionService;
import com.edupack.EmployeeEngagement.context.services.commands.CreateHumanResourceEngagementSection;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.EmployeeEngagement.context.services.serviceImpl
 * @DATE : 09/22/2025-12:32
 */
@Service
public class HumanResourceEngagementSectionServiceImpl extends DomainServiceImpl<HumanResourceEngagementSection, CreateHumanResourceEngagementSection,CreateHumanResourceEngagementSection> implements
        HumanResourceEngagementSectionService {

    private final HumanResourceEngagementSectionRepository humanResourceEngagementSectionRepository;

    public HumanResourceEngagementSectionServiceImpl(HumanResourceEngagementSectionRepository humanResourceEngagementSectionRepository) {
        super(humanResourceEngagementSectionRepository);
        this.humanResourceEngagementSectionRepository = humanResourceEngagementSectionRepository;
    }

    @Override
    protected Class<HumanResourceEngagementSection> getEntityClass() {
        return null;
    }

    @Override
    public HumanResourceEngagementSection create(CreateHumanResourceEngagementSection createHumanResourceEngagementSection) {
        try{
            if(humanResourceEngagementSectionRepository.existsByName(createHumanResourceEngagementSection.getName())){
                throw new InvalidRequestException("Section already exists");
            }
            val section = HumanResourceEngagementSection.fromCommand(createHumanResourceEngagementSection);
            return humanResourceEngagementSectionRepository.save(section);
        }catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public HumanResourceEngagementSection update(CreateHumanResourceEngagementSection createHumanResourceEngagementSection) {
        try{
            if(humanResourceEngagementSectionRepository.existsByNameAndIdIsNot(createHumanResourceEngagementSection.getName(), createHumanResourceEngagementSection.getId())){
                throw new InvalidRequestException("Section already exists");
            }
            val section = findById(createHumanResourceEngagementSection.getId());
            section.update(createHumanResourceEngagementSection);
            return humanResourceEngagementSectionRepository.save(section);
        }catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}
