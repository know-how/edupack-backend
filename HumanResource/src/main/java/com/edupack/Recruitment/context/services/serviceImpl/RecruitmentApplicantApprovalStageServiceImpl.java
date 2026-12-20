package com.edupack.Recruitment.context.services.serviceImpl;

import com.edupack.Recruitment.context.Models.RecruitmentApplicantApprovalStage;
import com.edupack.Recruitment.context.Repositories.RecruitmentApplicantApprovalStageRepository;
import com.edupack.Recruitment.context.services.RecruitmentApplicantApprovalStageService;
import com.edupack.Recruitment.context.services.commands.StagePriorityCommand;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.commons.jpa.commands.CreateStage;
import com.edupack.commons.service.DomainServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class RecruitmentApplicantApprovalStageServiceImpl
        extends DomainServiceImpl<RecruitmentApplicantApprovalStage, CreateStage, CreateStage>
        implements RecruitmentApplicantApprovalStageService {

    private final RecruitmentApplicantApprovalStageRepository recruitmentApplicantApprovalStageRepository;

    public RecruitmentApplicantApprovalStageServiceImpl(
            RecruitmentApplicantApprovalStageRepository recruitmentApplicantApprovalStageRepository) {
        super(recruitmentApplicantApprovalStageRepository);
        this.recruitmentApplicantApprovalStageRepository = recruitmentApplicantApprovalStageRepository;
    }

    @Override
    @Transactional
    public RecruitmentApplicantApprovalStage create(CreateStage createStage) {
        if (createStage == null || !StringUtils.hasText(createStage.getName())) {
            throw new InvalidRequestException("Stage name is required");
        }
        String name = createStage.getName().trim();
        if (recruitmentApplicantApprovalStageRepository.existsByName(name)) {
            throw new InvalidRequestException("Stage already exists");
        }
        RecruitmentApplicantApprovalStage stage = new RecruitmentApplicantApprovalStage();
        stage.setName(name);
        stage.setDescription(StringUtils.hasText(createStage.getDescription())
                ? createStage.getDescription().trim() : null);
        stage.setActive(true);
        stage.setDeleted(false);
        if (createStage.getPriority() > 0) {
            stage.setPriority(createStage.getPriority());
        } else {
            Integer max = recruitmentApplicantApprovalStageRepository.max();
            stage.setPriority((max == null ? 0 : max) + 1);
        }
        return recruitmentApplicantApprovalStageRepository.save(stage);
    }

    @Override
    @Transactional
    public RecruitmentApplicantApprovalStage update(CreateStage updateStage) {
        if (updateStage == null || updateStage.getId() <= 0) {
            throw new InvalidRequestException("Stage id is required");
        }
        RecruitmentApplicantApprovalStage stage = recruitmentApplicantApprovalStageRepository
                .findById(updateStage.getId())
                .orElseThrow(() -> new RecordNotFoundException("Stage not found: " + updateStage.getId()));
        if (StringUtils.hasText(updateStage.getName())) {
            String name = updateStage.getName().trim();
            if (recruitmentApplicantApprovalStageRepository.existsByNameAndIdIsNot(name, stage.getId())) {
                throw new InvalidRequestException("Stage already exists");
            }
            stage.setName(name);
        }
        if (updateStage.getDescription() != null) {
            stage.setDescription(updateStage.getDescription().trim());
        }
        // Priority is managed through the reorder dialog (setPriorities); preserve it here.
        if (updateStage.getPriority() > 0 && updateStage.getPriority() != stage.getPriority()) {
            stage.setPriority(updateStage.getPriority());
        }
        return recruitmentApplicantApprovalStageRepository.save(stage);
    }

    @Override
    protected Class<RecruitmentApplicantApprovalStage> getEntityClass() {
        return RecruitmentApplicantApprovalStage.class;
    }

    @Override
    public Integer findMinimum() {
        return recruitmentApplicantApprovalStageRepository.min();
    }

    @Override
    public RecruitmentApplicantApprovalStage findByPriority(int priority) {
        return recruitmentApplicantApprovalStageRepository.findByPriority(priority)
                .orElseThrow(() -> new RecordNotFoundException("Record not found"));
    }

    @Override
    public Integer findMax() {
        return recruitmentApplicantApprovalStageRepository.max();
    }

    @Override
    @Transactional
    public List<RecruitmentApplicantApprovalStage> setPriorities(List<StagePriorityCommand> priority) {
        if (priority == null || priority.isEmpty()) {
            throw new InvalidRequestException("Stage priority list is required");
        }
        List<RecruitmentApplicantApprovalStage> all = new ArrayList<>(
                recruitmentApplicantApprovalStageRepository.findAll());
        Map<Long, Integer> requestedOrder = new HashMap<>();
        int fallback = 1;
        for (StagePriorityCommand command : priority) {
            if (command == null || command.id() == null) {
                continue;
            }
            int desired = command.priority() != null && command.priority() > 0
                    ? command.priority() : fallback;
            requestedOrder.put(command.id(), desired);
            fallback++;
        }
        // Normalise duplicates/conflicts while keeping the requested order deterministic.
        all.sort(Comparator
                .comparingInt((RecruitmentApplicantApprovalStage s) ->
                        requestedOrder.getOrDefault(s.getId(),
                                s.getPriority() == null ? Integer.MAX_VALUE : s.getPriority()))
                .thenComparingLong(RecruitmentApplicantApprovalStage::getId));
        int next = 1;
        List<RecruitmentApplicantApprovalStage> saved = new ArrayList<>();
        for (RecruitmentApplicantApprovalStage stage : all) {
            if (stage.isDeleted()) {
                continue;
            }
            stage.setPriority(next++);
            saved.add(recruitmentApplicantApprovalStageRepository.save(stage));
        }
        return saved;
    }

    @Override
    public RecruitmentApplicantApprovalStage getFinalStage() {
        Integer max = recruitmentApplicantApprovalStageRepository.max();
        if (max == null) {
            throw new InvalidRequestException("No recruitment approval stages configured");
        }
        return recruitmentApplicantApprovalStageRepository.findByPriority(max)
                .orElseThrow(() -> new RecordNotFoundException("Record not found"));
    }
}
