package com.vkr.SmartQueueAppServer.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@Table(name = "taken_groups")
public class TakenGroup {
    @EmbeddedId
    private TakenGroupKey key;
    @ManyToOne
    @MapsId("groupId")
    @JoinColumn(name = "group_id")
    @JsonIgnore
    private Group group;
    @ManyToOne
    @MapsId("queueId")
    @JoinColumn(name = "queue_id")
    @JsonIgnore
    private Queue queue;
    private Boolean isPriority;
}
