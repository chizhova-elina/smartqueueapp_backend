package com.vkr.SmartQueueAppServer.controllers;

import com.vkr.SmartQueueAppServer.DTOs.RegisterDTO;
import com.vkr.SmartQueueAppServer.entities.Role;
import com.vkr.SmartQueueAppServer.entities.User;
import com.vkr.SmartQueueAppServer.repositories.RoleRepository;
import com.vkr.SmartQueueAppServer.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashSet;
import java.util.Set;

@RestController
public class RegisterController {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/registration")
    public ResponseEntity<User> registerUser(@RequestBody RegisterDTO registrationDTO) {

        Role role = roleRepository.findByName(registrationDTO.getRoleName())
                .orElseThrow(() -> new RuntimeException("Role not found: " + registrationDTO.getRoleName()));

        User user = new User();
        user.setName(registrationDTO.getName());
        user.setSurname(registrationDTO.getSurname());
        user.setPatronymic(registrationDTO.getPatronymic());
        user.setPassword(passwordEncoder.encode(registrationDTO.getPassword()));

        Set<Role> roles = new HashSet<>();
        roles.add(role);
        if(registrationDTO.getRoleName().equals("GROUP_LEADER")) roles.add(roleRepository.findByName("STUDENT")
                .orElseThrow(() -> new RuntimeException("Role not found: " + registrationDTO.getRoleName())));
        user.setRoles(roles);

        userRepository.save(user);

        return new ResponseEntity<>(HttpStatus.CREATED);
    }
}
