package com.edupack.TimeAttendance.context.Repositories;

import com.edupack.TimeAttendance.context.models.HumanResourceTimeTracking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HumanResourceTimeTrackingRepository extends JpaRepository<HumanResourceTimeTracking, Long> {
}
