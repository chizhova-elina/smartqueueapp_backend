package com.vkr.SmartQueueAppServer.controllers;

import com.vkr.SmartQueueAppServer.DTOs.AppointmentReceiveDTO;
import com.vkr.SmartQueueAppServer.DTOs.QueueReceiveDTO;
import com.vkr.SmartQueueAppServer.entities.*;
import com.vkr.SmartQueueAppServer.entities.Queue;
import com.vkr.SmartQueueAppServer.repositories.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/queue")
public class QueueController {
    @Autowired
    private QueueRepository queueRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private GroupRepository groupRepository;
    @Autowired
    private AppointmentRepository appointmentRepository;
    @Autowired
    private TakenGroupRepository takenGroupRepository;
    @Autowired
    private LeaveTimeRepository leaveTimeRepository;


    @DeleteMapping("/{id}/delete")
    public ResponseEntity<Queue> deleteQueue(@PathVariable Long id) {
        Optional<Queue> oq = queueRepository.findById(id);
        if (oq.isPresent()) {
            queueRepository.delete(oq.get());
            return new ResponseEntity(HttpStatus.NO_CONTENT);
        }
        else {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "group not found");
        }
    }

    @GetMapping("/{id}")
    public QueueReceiveDTO getQueue(@PathVariable Long id){
        Optional<Queue> oq = Optional.ofNullable(queueRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Queue not found with id: " + id
                )));
        Queue queue = oq.get();
        QueueReceiveDTO queueDto = new QueueReceiveDTO();
        queueDto.setId(queue.getId());
        queueDto.setType(queue.getType());
        queueDto.setName(queue.getName());
        queueDto.setTeacher(queue.getTeacher());
        if(queue.getLatitude()!=null && queue.getLongitude()!=null){
            queueDto.setLatitude(queue.getLatitude());
            queueDto.setLongitude(queue.getLongitude());
        }
        Set<Group> groups = Optional.ofNullable(queue.getGroups())
                .orElse(Collections.emptySet())
                .stream()
                .map(TakenGroup::getGroup)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        queueDto.setGroups(groups);
        Set<Group> priorities = Optional.ofNullable(queue.getGroups())
                .orElse(Collections.emptySet())
                .stream()
                .filter(tg -> Optional.ofNullable(tg.getIsPriority()).orElse(false))
                .map(TakenGroup::getGroup)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        queueDto.setPriorities(priorities);
        List<AppointmentReceiveDTO> appointmenetDtos = new ArrayList<>();
        for(Appointment appointment : queue.getAppointments()){
            AppointmentReceiveDTO appointmentDto = new AppointmentReceiveDTO();
            appointmentDto.setNumber(appointment.getNumber());
            appointmentDto.setPassed(appointment.isPassed());
            appointmentDto.setStudent(appointment.getStudent());
            appointmenetDtos.add(appointmentDto);
        }
        queueDto.setAppointments(appointmenetDtos);
        return queueDto;
    }

    @PutMapping("/{queueId}/new-cycle")
    public ResponseEntity<Queue> newCycle(@PathVariable("queueId") Long queueId){
        Optional<Queue> oq = Optional.ofNullable(queueRepository.findById(queueId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Queue not found with id: " + queueId
                )));
        Queue queue = oq.get();
        for (Appointment appointment : queue.getAppointments()){
            appointment.setPassed(false);
        }
        return ResponseEntity.ok(queueRepository.save(queue));
    }

    @PutMapping("/{queueId}/pass-student/{studentId}")
    public ResponseEntity<Appointment> passStudent(@PathVariable Long queueId, @PathVariable Long studentId){
        Optional<Appointment> oa = appointmentRepository.findByStudentIdAndQueueId(studentId, queueId);
        Appointment appointment = new Appointment();
        if(oa.isPresent()){
            appointment = oa.get();
        }
        appointment.setPassed(true);
        appointmentRepository.save(appointment);

        // сбор данных для оценки времени ожидания
        Queue queue = appointment.getQueue();
        if(queue.getType().equals("live")){
            LeaveTime lt = new LeaveTime();
            lt.setQueueId(queue.getId());
            lt.setTeacher(queue.getTeacher());
            leaveTimeRepository.save(lt);
        }

        return ResponseEntity.ok(appointment);
    }
}
