package com.edupack.propertymanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.propertymanagement.Model.PropertyDocument;

import java.util.List;

public interface PropertyDocumentRepository extends BaseDao<PropertyDocument> {

    List<PropertyDocument> findByPropertyIdOrderByIdDesc(Long propertyId);

    long countByDeletedFalse();
}
