package com.edupack.admission.Repositories;

import com.edupack.admission.Models.User;
import com.edupack.admission.Models.UserRoles;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.com.edupac.Repositories
 * @Date 6/11/2022
 */
public interface UserRepository extends JpaRepository<User, Long> {
}
