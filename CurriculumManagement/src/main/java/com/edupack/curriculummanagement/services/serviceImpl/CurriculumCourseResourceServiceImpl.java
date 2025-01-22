package com.edupack.curriculummanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.curriculummanagement.Models.CurriculumCourseResource;
import com.edupack.curriculummanagement.Repositories.CurriculumCourseRepository;
import com.edupack.curriculummanagement.Repositories.CurriculumCourseResourceRepository;
import com.edupack.curriculummanagement.services.CurriculumCourseResourceService;
import com.edupack.curriculummanagement.services.commands.CreateCurriculumCourseResource;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.curriculummanagement.services.serviceImpl
 * @DATE : 01/19/2025
 */
@Service
public class CurriculumCourseResourceServiceImpl extends DomainServiceImpl<CurriculumCourseResource, CreateCurriculumCourseResource,CreateCurriculumCourseResource> implements
        CurriculumCourseResourceService {
    private CurriculumCourseResourceRepository curriculumCourseResourceRepository;
    private CurriculumCourseRepository curriculumCourseRepository;

    public CurriculumCourseResourceServiceImpl(CurriculumCourseResourceRepository curriculumCourseResourceRepository, CurriculumCourseRepository curriculumCourseRepository) {
        super(curriculumCourseResourceRepository);
        this.curriculumCourseResourceRepository = curriculumCourseResourceRepository;
        this.curriculumCourseRepository = curriculumCourseRepository;
    }

    @Override
    protected Class<CurriculumCourseResource> getEntityClass() {
        return null;
    }

    @Override
    public CurriculumCourseResource create(CreateCurriculumCourseResource createCurriculumCourseResource) {
        try{
            if (curriculumCourseResourceRepository.existsByName(createCurriculumCourseResource.getName())) {
                throw new InvalidRequestException("Curriculum course resource already exists with this name : " + createCurriculumCourseResource.getName());
            }
            val course = curriculumCourseRepository.findById(createCurriculumCourseResource.getCurriculumCourseId())
                    .orElseThrow(()->new RecordNotFoundException("Course not found : " + createCurriculumCourseResource.getCurriculumCourseId()));
            val resource = CurriculumCourseResource.fromCommand(createCurriculumCourseResource);
            resource.setCurriculumCourse(course);
            return curriculumCourseResourceRepository.save(resource);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public CurriculumCourseResource update(CreateCurriculumCourseResource createCurriculumCourseResource) {
        try {
            if(curriculumCourseResourceRepository.existsByNameAndIdIsNot(createCurriculumCourseResource.getName(), createCurriculumCourseResource.getId())) {
                throw new InvalidRequestException("Course Resource already exists with this name : " + createCurriculumCourseResource.getName());
            }
            val resource = findById(createCurriculumCourseResource.getId());
            val course = curriculumCourseRepository.findById(createCurriculumCourseResource.getCurriculumCourseId())
                    .orElseThrow(()->new InvalidRequestException("Course not found : " + createCurriculumCourseResource.getCurriculumCourseId()));

            resource.update(createCurriculumCourseResource);
            resource.setCurriculumCourse(course);
            return curriculumCourseResourceRepository.save(resource);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}
