package com.edupack.propertymanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.propertymanagement.Model.PropertyOwnership;

import java.util.List;

public interface PropertyOwnershipRepository extends BaseDao<PropertyOwnership> {

    List<PropertyOwnership> findByPropertyIdOrderByIdDesc(Long propertyId);

    boolean existsByCessionNumber(Integer cessionNumber);
}
