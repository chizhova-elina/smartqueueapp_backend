package com.vkr.SmartQueueAppServer.entities;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Objects;

@Entity
@Data
@NoArgsConstructor
@Table(name = "appointments")
public class Appointment {
    @EmbeddedId
    private AppointmentKey key;
    @ManyToOne
    @MapsId("queueId")
    @JoinColumn(name = "queue_id")
    private Queue queue;
    @ManyToOne
    @MapsId("studentId")
    @JoinColumn(name = "student_id")
    private User student;

    @Column(nullable = false)
    private int number;

    @Column(columnDefinition = "BIT(1) DEFAULT 0")
    private boolean passed;
}
