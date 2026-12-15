package com.edupack.filemovement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.filemovement.Model.FileHistory;

import java.util.List;

public interface FileHistoryRepository extends BaseDao<FileHistory> {

    List<FileHistory> findByFileDetailIdOrderByIdDesc(Long fileDetailId);
}
