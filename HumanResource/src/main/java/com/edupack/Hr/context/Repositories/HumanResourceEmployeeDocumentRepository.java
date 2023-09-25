package com.edupack.Hr.context.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Hr.context.Models.HumanResourceEmployeeDocument;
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
