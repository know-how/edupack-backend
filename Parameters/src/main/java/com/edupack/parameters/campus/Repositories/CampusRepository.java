package com.edupack.parameters.campus.Repositories; // Package Repositories

import com.edupack.parameters.campus.Models.Campus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CampusRepository extends JpaRepository<Campus, Long>, JpaSpecificationExecutor<Campus> {
}
