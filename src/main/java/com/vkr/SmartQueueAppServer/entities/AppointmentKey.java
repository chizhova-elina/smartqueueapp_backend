package com.vkr.SmartQueueAppServer.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Data;

import java.io.Serializable;

@Data
@Embeddable
public class AppointmentKey implements Serializable {
    @Column(name = "queue_id")
    private Long queueId;
    @Column(name = "student_id")
    private Long studentId;
}
