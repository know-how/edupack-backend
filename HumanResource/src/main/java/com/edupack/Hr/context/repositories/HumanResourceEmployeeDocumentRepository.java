package com.edupack.Hr.context.repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.Hr.context.models.HumanResourceEmployee;
import com.edupack.Hr.context.models.HumanResourceEmployeeDocument;
import org.springframework.stereotype.Repository;

import java.util.Collection;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.context.repositories
 * @Date 15/11/2022
 */
@Repository
public interface HumanResourceEmployeeDocumentRepository extends BaseDao<HumanResourceEmployeeDocument> {
    Collection<HumanResourceEmployeeDocument> findAllByEmployee(HumanResourceEmployee employee);
}
