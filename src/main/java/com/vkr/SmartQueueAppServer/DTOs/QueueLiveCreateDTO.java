package com.vkr.SmartQueueAppServer.DTOs;

import com.vkr.SmartQueueAppServer.entities.Group;
import lombok.Data;

import java.util.Set;

@Data
public class QueueLiveCreateDTO {
    private String name;
    private Double latitude;
    private Double longitude;
    private Set<Group> groups;
    private Set<Group> priorities;
}
