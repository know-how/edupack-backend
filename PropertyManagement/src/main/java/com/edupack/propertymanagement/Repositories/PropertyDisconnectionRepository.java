package com.edupack.propertymanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.propertymanagement.Model.PropertyDisconnection;

import java.util.List;

public interface PropertyDisconnectionRepository extends BaseDao<PropertyDisconnection> {

    List<PropertyDisconnection> findByPropertyIdOrderByIdDesc(Long propertyId);

    List<PropertyDisconnection> findByStatusOrderByIdDesc(String status);

    long countByStatusAndDeletedFalse(String status);
}
