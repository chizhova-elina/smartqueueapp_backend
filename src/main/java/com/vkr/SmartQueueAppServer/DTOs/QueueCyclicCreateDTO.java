package com.vkr.SmartQueueAppServer.DTOs;

import com.vkr.SmartQueueAppServer.entities.Group;
import lombok.Data;

import java.util.Set;

@Data
public class QueueCyclicCreateDTO {
    private String name;
    private Set<Group> groups;
}
