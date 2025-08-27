package com.vkr.SmartQueueAppServer.DTOs;

import com.vkr.SmartQueueAppServer.entities.User;
import lombok.Data;

@Data
public class AppointmentReceiveDTO {
    private User student;
    private int number;
    private boolean passed;
}
