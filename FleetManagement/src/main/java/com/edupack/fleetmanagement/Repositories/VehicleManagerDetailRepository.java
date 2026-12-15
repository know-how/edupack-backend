package com.edupack.fleetmanagement.Repositories;

import com.edupack.fleetmanagement.Model.VehicleManagerDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface VehicleManagerDetailRepository
        extends JpaRepository<VehicleManagerDetail, Long>, JpaSpecificationExecutor<VehicleManagerDetail> {
}
