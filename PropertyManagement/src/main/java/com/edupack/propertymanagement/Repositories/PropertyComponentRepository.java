package com.edupack.propertymanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.propertymanagement.Model.PropertyComponent;

import java.util.List;
import java.util.Optional;

public interface PropertyComponentRepository extends BaseDao<PropertyComponent> {

    List<PropertyComponent> findByPropertyIdAndDeletedFalseOrderByIdAsc(Long propertyId);

    Optional<PropertyComponent> findByIdAndDeletedFalse(Long id);
}
