package com.vkr.SmartQueueAppServer.controllers;

import com.vkr.SmartQueueAppServer.DTOs.GroupUpdateDTO;
import com.vkr.SmartQueueAppServer.entities.Group;
import com.vkr.SmartQueueAppServer.entities.TakenGroup;
import com.vkr.SmartQueueAppServer.repositories.GroupRepository;
import com.vkr.SmartQueueAppServer.repositories.TakenGroupRepository;
import com.vkr.SmartQueueAppServer.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@RestController
@RequestMapping("/group")
public class GroupController {
    @Autowired
    private GroupRepository groupRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private TakenGroupRepository takenGroupRepository;

    @DeleteMapping("/{id}/delete")
    public ResponseEntity<Group> deleteGroup(@PathVariable Long id) {
        Optional<Group> group = groupRepository.findById(id);
        if (group.isPresent()) {
            for(TakenGroup tg : group.get().getQueues()){
                takenGroupRepository.delete(tg);
            }
            groupRepository.delete(group.get());
            return new ResponseEntity(HttpStatus.NO_CONTENT);
        }
        else {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "group not found");
        }
    }

    @PutMapping("/{id}/update")
    public ResponseEntity<Group> updateGroup(
            @PathVariable Long id,
            @RequestBody GroupUpdateDTO groupDetails) {

        Group group = groupRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Group not found with id: " + id
                ));

        if (groupDetails.getName() != null) {
            group.setName(groupDetails.getName());
        }

        if (groupDetails.getStudents() != null) {
            group.setStudents(groupDetails.getStudents());
        }
        if (groupDetails.getTeachers() != null) {
            group.setTeachers(groupDetails.getTeachers());
        }
        groupRepository.save(group);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
