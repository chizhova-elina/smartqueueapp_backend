package com.vkr.SmartQueueAppServer.DTOs;

import com.vkr.SmartQueueAppServer.entities.User;
import lombok.Data;

import java.util.Set;

@Data
public class GroupUpdateDTO {
    private String name;

    private Set<User> students;
    private Set<User> teachers;
}
