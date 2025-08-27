package com.vkr.SmartQueueAppServer.DTOs;

import lombok.Data;

@Data
public class RegisterDTO {
    private String name;
    private String surname;
    private String patronymic;
    private String password;
    private String roleName;
}
