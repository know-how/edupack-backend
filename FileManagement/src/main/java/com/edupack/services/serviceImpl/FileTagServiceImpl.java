package com.edupack.services.serviceImpl;

import com.edupack.Models.FileTag;
import com.edupack.Repositories.FileTagRepository;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.jpa.BaseDao;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.services.FileTagService;
import com.edupack.services.commands.CreateFileTag;
import org.springframework.stereotype.Service;

import java.lang.reflect.InvocationTargetException;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.services.serviceImpl
 * @DATE : 08/24/2025
 */
@Service
public class FileTagServiceImpl extends DomainServiceImpl<FileTag, CreateFileTag, CreateFileTag> implements
        FileTagService {

    private final FileTagRepository fileTagRepository;

    public FileTagServiceImpl(FileTagRepository fileTagRepository) {
        super(fileTagRepository);
        this.fileTagRepository = fileTagRepository;
    }

    @Override
    protected Class<FileTag> getEntityClass() {
        return null;
    }

    @Override
    public FileTag create(CreateFileTag createFileTag) {
        try{
            if(fileTagRepository.existsByName(createFileTag.getName())){
                throw new InvalidRequestException("File Tag already exists");
            }
            FileTag fileTag =FileTag.fromCommand(createFileTag);
            return fileTagRepository.save(fileTag);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public FileTag update(CreateFileTag createFileTag) {
        try{
            if(fileTagRepository.existsByNameAndIdIsNot(createFileTag.getName(),createFileTag.getId())){
                throw new InvalidRequestException("File Tag with that nam already exists");
            }
            FileTag fileTag =findById(createFileTag.getId());
            fileTag.update(createFileTag);
            return fileTagRepository.save(fileTag);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}
