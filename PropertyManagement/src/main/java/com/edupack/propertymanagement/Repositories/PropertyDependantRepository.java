package com.edupack.propertymanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.propertymanagement.Model.PropertyDependant;

import java.util.List;

public interface PropertyDependantRepository extends BaseDao<PropertyDependant> {

    List<PropertyDependant> findByPropertyIdOrderByIdAsc(Long propertyId);

    void deleteByPropertyId(Long propertyId);
}
