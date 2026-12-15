package com.edupack.propertymanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.propertymanagement.Model.PropertyConnection;

import java.util.List;

public interface PropertyConnectionRepository extends BaseDao<PropertyConnection> {

    List<PropertyConnection> findByDisconnectionIdOrderByIdAsc(Long disconnectionId);
}
