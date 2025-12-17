package com.edupack.EmployeeEngagement.context.services.serviceImpl;

import com.edupack.EmployeeEngagement.context.Models.HumanResourceEngagementAnswerCategory;
import com.edupack.EmployeeEngagement.context.Models.HumanResourceEngagementQuestion;
import com.edupack.EmployeeEngagement.context.Models.HumanResourceEngagementSection;
import com.edupack.EmployeeEngagement.context.Repositories.HumanResourceEngagementAnswerCategoryRepository;
import com.edupack.EmployeeEngagement.context.Repositories.HumanResourceEngagementQuestionRepository;
import com.edupack.EmployeeEngagement.context.Repositories.HumanResourceEngagementSectionRepository;
import com.edupack.EmployeeEngagement.context.services.HumanResourceEngagementQuestionService;
import com.edupack.EmployeeEngagement.context.services.commands.CreateHumanResourceEngagementBatchQuestionSaveDTO;
import com.edupack.EmployeeEngagement.context.services.commands.CreateHumanResourceEngagementQuestion;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.commons.service.DomainServiceImpl;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.val;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.EmployeeEngagement.context.services.serviceImpl
 * @DATE : 09/20/2025-23:56
 */
@Service
public class HumanResourceEngagementQuestionServiceImpl extends DomainServiceImpl<HumanResourceEngagementQuestion, CreateHumanResourceEngagementQuestion, CreateHumanResourceEngagementQuestion> implements
        HumanResourceEngagementQuestionService {

    private final HumanResourceEngagementQuestionRepository humanResourceEngagementQuestionRepository;
    private final HumanResourceEngagementSectionRepository humanResourceEngagementSectionRepository;
    private final HumanResourceEngagementAnswerCategoryRepository humanResourceEngagementAnswerCategoryRepository;

    public HumanResourceEngagementQuestionServiceImpl(HumanResourceEngagementQuestionRepository humanResourceEngagementQuestionRepository, HumanResourceEngagementSectionRepository humanResourceEngagementSectionRepository, HumanResourceEngagementAnswerCategoryRepository humanResourceEngagementAnswerCategoryRepository) {
        super(humanResourceEngagementQuestionRepository);
        this.humanResourceEngagementQuestionRepository = humanResourceEngagementQuestionRepository;
        this.humanResourceEngagementSectionRepository = humanResourceEngagementSectionRepository;
        this.humanResourceEngagementAnswerCategoryRepository = humanResourceEngagementAnswerCategoryRepository;
    }

    @Override
    protected Class<HumanResourceEngagementQuestion> getEntityClass() {
        return null;
    }

    @Override
    public HumanResourceEngagementQuestion create(CreateHumanResourceEngagementQuestion createHumanResourceEngagementQuestion) {
        try{
            val section = humanResourceEngagementSectionRepository.findById(createHumanResourceEngagementQuestion.getSectionId())
                    .orElseThrow(() -> new RecordNotFoundException("No section"));

            val answerCategory = humanResourceEngagementAnswerCategoryRepository.findById(createHumanResourceEngagementQuestion.getAnswerCategoryId())
                    .orElseThrow(() -> new RecordNotFoundException("No answer category"));
            if (humanResourceEngagementQuestionRepository.existsByQuestionAndSection(createHumanResourceEngagementQuestion.getQuestion(), section)){
                throw new InvalidRequestException("Question already exists");
            }
            HumanResourceEngagementQuestion question = HumanResourceEngagementQuestion.fromCommand(createHumanResourceEngagementQuestion);
            question.setSection(section);
            question.setAnswerCategory(answerCategory);
            return humanResourceEngagementQuestionRepository.save(question);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public HumanResourceEngagementQuestion update(CreateHumanResourceEngagementQuestion createHumanResourceEngagementQuestion) {
        try{
            val section = humanResourceEngagementSectionRepository.findById(createHumanResourceEngagementQuestion.getSectionId())
                    .orElseThrow(() -> new RecordNotFoundException("No section"));

            val answerCategory = humanResourceEngagementAnswerCategoryRepository.findById(createHumanResourceEngagementQuestion.getAnswerCategoryId())
                    .orElseThrow(() -> new RecordNotFoundException("No answer category"));
            if (humanResourceEngagementQuestionRepository.existsByQuestionAndSectionAndIdIsNot(createHumanResourceEngagementQuestion.getQuestion(), section, createHumanResourceEngagementQuestion.getId())){
                throw new InvalidRequestException("Question already exists");
            }
            HumanResourceEngagementQuestion question = findById(createHumanResourceEngagementQuestion.getId());
            question.setSection(section);
            question.setAnswerCategory(answerCategory);
            question.update(createHumanResourceEngagementQuestion);
            return humanResourceEngagementQuestionRepository.save(question);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Collection<HumanResourceEngagementQuestion> findQuestionBySection(Long sectionId) {
        val section = humanResourceEngagementSectionRepository.findById(sectionId)
                .orElseThrow(() -> new RecordNotFoundException("No section"));
        return humanResourceEngagementQuestionRepository.findQuestionBySection(section);
    }

    @Transactional
    @Override
    public List<HumanResourceEngagementQuestion> batchSaveOrUpdate(List<CreateHumanResourceEngagementBatchQuestionSaveDTO> questionDTOs) {
        // You would implement the logic here to convert DTOs to entities,
        // save them, and then convert the saved entities back.
        // This is a placeholder for that logic.
        try {
            List<HumanResourceEngagementQuestion> questionsToSave = new ArrayList<>();

            for (CreateHumanResourceEngagementBatchQuestionSaveDTO dto : questionDTOs) {
                HumanResourceEngagementQuestion question;

                System.out.println(dto);

                if (dto.getId() != null) {
                    // UPDATE: Fetch the existing question from the database
                    question = humanResourceEngagementQuestionRepository.findById(dto.getId())
                            .orElseThrow(() -> new EntityNotFoundException("Question not found with id: " + dto.getId()));
                } else {
                    // CREATE: Instantiate a new question entity
                    question = new HumanResourceEngagementQuestion();
                }

                // Map data from the DTO to the JPA entity
                mapDtoToEntity(dto, question);
                questionsToSave.add(question);
            }

            // Save all created/updated entities in a single database operation
            return humanResourceEngagementQuestionRepository.saveAll(questionsToSave);
        }catch (RuntimeException e){
            throw new RuntimeException(e);
        }
    }

    /**
     * Helper method to transfer data from a DTO to a JPA Entity, handling relationships.
     *
     * @param dto The source DTO.
     * @param entity The target JPA Entity.
     */
    private void mapDtoToEntity(CreateHumanResourceEngagementBatchQuestionSaveDTO dto, HumanResourceEngagementQuestion entity) {
        entity.setQuestion(dto.getQuestion());
        entity.setType(dto.getType());
        entity.setRequired(dto.isRequired());

        // --- Handle Relationships ---
        // This is the correct way to link to existing entities.
        // We create "proxy" objects with just the ID. Hibernate/JPA is smart enough
        // to use these proxies to set up the foreign key relationships without needing
        // to fetch the full Section or AnswerCategory objects from the database first.

        if (dto.getSectionId() != null) {
            HumanResourceEngagementSection sectionProxy = humanResourceEngagementSectionRepository.findById(dto.getSectionId())
                    .orElseThrow(()-> new InvalidRequestException("Please section is required"));
            entity.setSection(sectionProxy);
        }

        if (dto.getAnswerCategoryId() != null) {
            HumanResourceEngagementAnswerCategory categoryProxy = new HumanResourceEngagementAnswerCategory();
            categoryProxy.setId(dto.getAnswerCategoryId());
            entity.setAnswerCategory(categoryProxy);
        }
    }
}
