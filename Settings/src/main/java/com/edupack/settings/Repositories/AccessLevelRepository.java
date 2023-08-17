package com.edupack.admission.Repositories;

import com.edupack.admission.Models.AccessLevel;
import jdk.jfr.Registered;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.com.edupac.Repositories
 * @Date 6/11/2022
 */
@Repository
public interface AccessLevelRepository extends JpaRepository<AccessLevel,Long> {
}
