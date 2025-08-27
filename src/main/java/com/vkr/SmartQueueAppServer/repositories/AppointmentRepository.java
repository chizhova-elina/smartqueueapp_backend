package com.vkr.SmartQueueAppServer.repositories;

import com.vkr.SmartQueueAppServer.entities.Appointment;
import com.vkr.SmartQueueAppServer.entities.AppointmentKey;
import com.vkr.SmartQueueAppServer.entities.Queue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, AppointmentKey> {
    boolean existsByStudentIdAndQueueId(Long studentId, Long queueId);

    List<Appointment> findByQueueOrderByNumberAsc(Queue queue);

    Optional<Appointment> findByStudentIdAndQueueId(Long studentId, Long queueId);

    @Query("SELECT COUNT(a) FROM Appointment a " +
            "WHERE a.queue.id = :queueId " +
            "AND a.number < (SELECT a2.number FROM Appointment a2 " +
            "WHERE a2.queue.id = :queueId AND a2.student.id = :studentId) " +
            "AND a.passed = false")
    int countPeopleBeforeStudentInQueue(
            @Param("queueId") Long queueId,
            @Param("studentId") Long studentId);
}
