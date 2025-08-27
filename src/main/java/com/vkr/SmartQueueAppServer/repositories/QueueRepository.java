package com.vkr.SmartQueueAppServer.repositories;

import com.vkr.SmartQueueAppServer.entities.Queue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface QueueRepository extends JpaRepository<Queue, Long> {
}
