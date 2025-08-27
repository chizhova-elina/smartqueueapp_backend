package com.vkr.SmartQueueAppServer.repositories;

import com.vkr.SmartQueueAppServer.entities.LeaveTime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LeaveTimeRepository extends JpaRepository<LeaveTime, Long> {
    List<LeaveTime> findByTeacherIdOrderByTimeAsc(Long teacherId);
}
