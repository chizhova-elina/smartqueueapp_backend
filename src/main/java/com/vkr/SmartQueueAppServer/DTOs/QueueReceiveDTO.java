package com.vkr.SmartQueueAppServer.DTOs;

import com.vkr.SmartQueueAppServer.entities.Group;
import com.vkr.SmartQueueAppServer.entities.User;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Data
public class QueueReceiveDTO {
    private Long id;
    private String name;
    private String type;
    private Double latitude;
    private Double longitude;
    private User teacher;
    private Set<Group> groups;
    private Set<Group> priorities;
    private List<AppointmentReceiveDTO> appointments;
}
