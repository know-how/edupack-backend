package com.edupack.systemmodules.repository;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.systemmodules.model.SystemModuleRegistry;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SystemModuleRegistryRepository extends BaseDao<SystemModuleRegistry> {

    List<SystemModuleRegistry> findByDeletedFalseOrderByCategoryAscDisplayNameAsc();

    Optional<SystemModuleRegistry> findByRouteAndDeletedFalse(String route);
}
