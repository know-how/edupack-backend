package com.edupack.propertymanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.propertymanagement.Model.PropertyServiceType;

import java.util.List;
import java.util.Optional;

public interface PropertyServiceTypeRepository extends BaseDao<PropertyServiceType> {

    Optional<PropertyServiceType> findByNameIgnoreCase(String name);

    List<PropertyServiceType> findByDeletedFalseOrderByNameAsc();
}
