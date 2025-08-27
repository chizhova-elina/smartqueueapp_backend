package com.vkr.SmartQueueAppServer.repositories;

import com.vkr.SmartQueueAppServer.entities.Group;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GroupRepository extends JpaRepository<Group, Long> {
    List<Group> findGroupsByGroupLeaderId(Long groupLeaderId);

    @Query("SELECT g FROM Group g JOIN g.teachers t WHERE t.id = :teacherId")
    List<Group> findGroupsByTeacherId(@Param("teacherId") Long teacherId);
}
