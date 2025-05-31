package com.edupack.Leave.context.Repositories;

import com.edupack.Leave.context.Models.HumanResourceLeaveAttachmentType;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Leave.context.Repositories
 * @DATE : 05/22/2025
 */
@Repository
public interface HumanResourceLeaveAttachmentTypeRepository extends BaseDao<HumanResourceLeaveAttachmentType> {
    boolean existsByDocumentName(String name);
    boolean existsByDocumentNameAndIdIsNot(String name, Long id);
}
