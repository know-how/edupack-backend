package com.edupack.filemovement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.filemovement.Model.FileContent;

import java.util.List;

public interface FileContentRepository extends BaseDao<FileContent> {

    List<FileContent> findByFileDetailIdOrderByIdAsc(Long fileDetailId);
}
