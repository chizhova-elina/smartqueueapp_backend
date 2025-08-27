package com.vkr.SmartQueueAppServer.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Data;

import java.io.Serializable;

@Data
@Embeddable
public class TakenGroupKey implements Serializable {
    @Column(name = "group_id")
    private Long groupId;
    @Column(name = "queue_id")
    private Long queueId;
}
