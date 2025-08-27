package com.vkr.SmartQueueAppServer.repositories;

import com.vkr.SmartQueueAppServer.entities.Group;
import com.vkr.SmartQueueAppServer.entities.Queue;
import com.vkr.SmartQueueAppServer.entities.TakenGroup;
import com.vkr.SmartQueueAppServer.entities.TakenGroupKey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TakenGroupRepository extends JpaRepository<TakenGroup, TakenGroupKey> {
    boolean existsByGroupAndQueue(Group group, Queue queue);
    TakenGroup findByGroupAndQueue(Group group, Queue queue);
}
