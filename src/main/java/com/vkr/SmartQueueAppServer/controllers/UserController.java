package com.vkr.SmartQueueAppServer.controllers;

import com.vkr.SmartQueueAppServer.DTOs.*;
import com.vkr.SmartQueueAppServer.entities.*;
import com.vkr.SmartQueueAppServer.entities.Queue;
import com.vkr.SmartQueueAppServer.repositories.*;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

@RestController
public class UserController {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private GroupRepository groupRepository;
    @Autowired
    private QueueRepository queueRepository;
    @Autowired
    private AppointmentRepository appointmentRepository;
    @Autowired
    private TakenGroupRepository takenGroupRepository;
    @Autowired
    private LeaveTimeRepository leaveTimeRepository;

    public UserDetails getLoggedInUserDetails(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication != null && authentication.getPrincipal()instanceof UserDetails){
            return (UserDetails) authentication.getPrincipal();
        }
        return null;
    }

    @GetMapping("/status")
    public ResponseEntity<String> getStatus(){
        Optional<User> ou = userRepository.findByUsername(getLoggedInUserDetails().getUsername());
        if (ou.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        User user = ou.get();
        Set<Role> roles = user.getRoles();

        String status = "";
        if (roles.stream().anyMatch(r -> r.getName().equals("TEACHER"))) {
            status = "TEACHER";
        } else if (roles.stream().anyMatch(r -> r.getName().equals("GROUP_LEADER"))) {
            status = "GROUP_LEADER";
        } else if (roles.stream().anyMatch(r -> r.getName().equals("STUDENT"))) {
            status = "STUDENT";
        }

        return ResponseEntity.ok("\"" + status + "\"");
    }

    @GetMapping("/id")
    public ResponseEntity<Long> getUserId(){
        Optional<User> ou = userRepository.findByUsername(getLoggedInUserDetails().getUsername());
        if (ou.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        User user = ou.get();

        return ResponseEntity.ok(user.getId());
    }

    @GetMapping("/teacher/groups")
    public List<Group> getGroupsByTeacher(){
        Optional<User> ou = userRepository.findByUsername(getLoggedInUserDetails().getUsername());
        User teacher = ou.get();
        return groupRepository.findGroupsByTeacherId(teacher.getId());
    }

    @GetMapping("/students/search")
    public List<User> searchStudents(@RequestParam String query) {
        return userRepository.findStudentsBySurnameOrNameStartingWith(query);
    }

    @GetMapping("/teachers/search")
    public List<User> searchTeachers(@RequestParam String query) {
        return userRepository.findTeachersBySurnameOrNameStartingWith(query);
    }

    @PostMapping("/groupleader/create-group")
    public ResponseEntity<Group> teacherCreateGroup(@RequestBody Group group){
        Optional<User> ou = userRepository.findByUsername(getLoggedInUserDetails().getUsername());
        User groupLeader = ou.get();
        group.setGroupLeader(groupLeader);
        groupRepository.save(group);
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    @PostMapping("/teacher/create-cyclicqueue")
    public Long createCyclicQueue(@RequestBody QueueCyclicCreateDTO request) {

        if (request.getName() == null || request.getName().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Queue name is required");
        }

        Optional<User> ou = userRepository.findByUsername(getLoggedInUserDetails().getUsername());
        User teacher = ou.get();

        Queue queue = new Queue();
        queue.setName(request.getName());
        queue.setTeacher(teacher);
        queue.setType("cyclic");

        Queue savedQueue = queueRepository.save(queue);

        if (request.getGroups() != null && !request.getGroups().isEmpty()) {
            for (Group group : request.getGroups()) {
                TakenGroup takenGroup = new TakenGroup();
                TakenGroupKey key = new TakenGroupKey();
                key.setGroupId(group.getId());
                key.setQueueId(savedQueue.getId());
                takenGroup.setKey(key);
                takenGroup.setGroup(group);
                takenGroup.setQueue(savedQueue);
                takenGroupRepository.save(takenGroup);
            }

            createCyclicAppointments(savedQueue, request.getGroups());
        }
        return savedQueue.getId();
    }

    private void createCyclicAppointments(Queue queue, Set<Group> groupRequests) {
        Map<Group, List<User>> groupStudentsMap = new HashMap<>();
        for (Group groupReq : groupRequests) {
            List<User> students = userRepository.findByGroupId(groupReq.getId());
            Collections.shuffle(students);
            groupStudentsMap.put(groupReq, students);
        }
        createAppointmentsForGroups(queue, groupStudentsMap);
    }

    private void createAppointmentsForGroups(Queue queue, Map<Group, List<User>> groupStudentsMap) {
        int currentNumber = 1;
        boolean hasStudents;
        do {
            hasStudents = false;
            for (Group group : groupStudentsMap.keySet()) {
                List<User> students = groupStudentsMap.get(group);
                if (students == null || students.isEmpty()) continue;
                hasStudents = true;
                User student = students.remove(0);
                Appointment appointment = new Appointment();
                AppointmentKey key = new AppointmentKey();
                key.setQueueId(queue.getId());
                key.setStudentId(student.getId());
                appointment.setKey(key);
                appointment.setQueue(queue);
                appointment.setStudent(student);
                boolean cont = queue.getAppointments().stream()
                        .anyMatch(app ->
                                app.getStudent().getId().equals(student.getId())
                        );

                if (!cont || queue.getType().equals("live")) {
                    appointment.setNumber(currentNumber++);
                    appointmentRepository.save(appointment);
                    queue.getAppointments().add(appointment);
                }
            }
        } while (hasStudents);
    }

    @PostMapping("/teacher/create-livequeue")
    public Long createLiveQueue(@RequestBody QueueLiveCreateDTO request) {

        if (request.getName() == null || request.getName().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Queue name is required");
        }

        Optional<User> ou = userRepository.findByUsername(getLoggedInUserDetails().getUsername());
        User teacher = ou.get();

        Queue queue = new Queue();
        queue.setName(request.getName());
        queue.setTeacher(teacher);
        queue.setType("live");
        if(request.getLatitude()!=null && request.getLongitude()!=null){
            queue.setLatitude(request.getLatitude());
            queue.setLongitude(request.getLongitude());
        }

        Queue savedQueue = queueRepository.save(queue);

        Set<Long> priorityGroupIds = request.getPriorities().stream()
                .map(Group::getId)
                .collect(Collectors.toSet());

        if (request.getGroups() != null && !request.getGroups().isEmpty()) {
            for (Group group : request.getGroups()) {
                TakenGroup takenGroup = new TakenGroup();
                TakenGroupKey key = new TakenGroupKey();
                key.setGroupId(group.getId());
                key.setQueueId(savedQueue.getId());
                takenGroup.setKey(key);
                takenGroup.setGroup(group);
                takenGroup.setQueue(savedQueue);
                if (priorityGroupIds.contains(group.getId())) {
                    takenGroup.setIsPriority(true);
                } else {
                    takenGroup.setIsPriority(false);
                }
                takenGroupRepository.save(takenGroup);
            }
        }
        return savedQueue.getId();
    }

    @GetMapping("/teacher/queues")
    public List<QueueReceiveDTO> getTeacherQueues(){
        List<QueueReceiveDTO> response = new ArrayList<>();
        Optional<User> ou = userRepository.findByUsername(getLoggedInUserDetails().getUsername());
        User teacher = ou.get();
        Set<Queue> queuesSet = teacher.getQueues();
        List<Queue> queues = List.copyOf(queuesSet);
        return transormQueues(queues);
    }

    @GetMapping("/groupleader/groups")
    public List<Group> getGroupsByGroupLeader(){
        Optional<User> ou = userRepository.findByUsername(getLoggedInUserDetails().getUsername());
        User groupLeader = ou.get();
        return groupRepository.findGroupsByGroupLeaderId(groupLeader.getId());
    }

    @GetMapping("/student/availablequeues")
    public List<QueueReceiveDTO> getAvailableQueuesForStudent() {
        Optional<User> ou = userRepository.findByUsername(getLoggedInUserDetails().getUsername());
        User student = ou.get();
        List<Queue> queues = student.getAppointments()
                .stream()
                .filter(app-> {
                    return (!app.isPassed() && app.getQueue().getType().equals("live") ||
                            app.getQueue().getType().equals("cyclic"));
                })
                .map(Appointment::getQueue)
                .collect(Collectors.toList());
        List<Queue> queuesSend = student.getGroups().stream()
                .flatMap(group -> group.getQueues().stream())
                .map(TakenGroup::getQueue)
                .filter(queue ->
                        queues.stream()
                                .noneMatch(existing -> existing.getId().equals(queue.getId()))
                )
                .collect(Collectors.toList());
        return transormQueues(queuesSend);
    }

    @GetMapping("/student/queues")
    public List<QueueReceiveDTO> getQueuesForStudent() {
        Optional<User> ou = userRepository.findByUsername(getLoggedInUserDetails().getUsername());
        User student = ou.get();
        List<Queue> queues = student.getAppointments()
                .stream()
                .filter(app-> {
                    return app.getQueue().getType().equals("cyclic") ||
                            (!app.isPassed() && app.getQueue().getType().equals("live"));
                })
                .map(Appointment::getQueue)
                .collect(Collectors.toList());
        return transormQueues(queues);
    }

    private List<QueueReceiveDTO> transormQueues(List<Queue> queues){
        List<QueueReceiveDTO> response = new ArrayList<>();
        for(Queue queue : queues){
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
            response.add(queueDto);
        }
        return response;
    }

    @PostMapping("/student/join-queue/{queueId}")
    public ResponseEntity<AppointmentReceiveDTO> addStudentToQueue(@PathVariable Long queueId) {
        Optional<User> ou = userRepository.findByUsername(getLoggedInUserDetails().getUsername());
        User student = ou.get();
        Queue queue = queueRepository.findById(queueId)
                .orElseThrow(() -> new EntityNotFoundException("Queue not found"));

        boolean hasAccess = student.getGroups().stream()
                .anyMatch(group -> takenGroupRepository.existsByGroupAndQueue(group, queue));

        if (!hasAccess) {
            throw new IllegalStateException("Student doesn't have access to this queue");
        }

        // Определяем, является ли студент приоритетным
        boolean isPriority = student.getGroups().stream()
                .anyMatch(group -> {
                    TakenGroup takenGroup = takenGroupRepository.findByGroupAndQueue(group, queue);
                    return takenGroup != null && Boolean.TRUE.equals(takenGroup.getIsPriority());
                });

        // Получаем текущие записи в очереди
        List<Appointment> existingAppointments = appointmentRepository.findByQueueOrderByNumberAsc(queue);

        // Определяем номер для нового студента
        int newNumber;
        int lastPriorityNumber = 0;
        if (isPriority) {
            // Находим последний приоритетный номер
            lastPriorityNumber = existingAppointments.stream()
                    .filter(app -> {
                        User appStudent = app.getStudent();
                        return appStudent.getGroups().stream()
                                .anyMatch(g -> {
                                    TakenGroup tg = takenGroupRepository.findByGroupAndQueue(g, queue);
                                    return tg != null && Boolean.TRUE.equals(tg.getIsPriority());
                                });
                    })
                    .mapToInt(Appointment::getNumber)
                    .max()
                    .orElse(0);

            newNumber = lastPriorityNumber + 1;

            // Сдвигаем остальных студентов на 1 позицию назад
            existingAppointments.stream()
                    .filter(app -> app.getNumber() >= newNumber)
                    .forEach(app -> {
                        app.setNumber(app.getNumber() + 1);
                        appointmentRepository.save(app);
                    });
        } else {
            // Неприоритетный студент - добавляем в конец
            newNumber = existingAppointments.stream()
                    .mapToInt(Appointment::getNumber)
                    .max()
                    .orElse(0) + 1;
        }

        // Создаем новую запись
        Appointment newAppointment = new Appointment();
        AppointmentKey key = new AppointmentKey();
        key.setQueueId(queueId);
        key.setStudentId(student.getId());

        newAppointment.setKey(key);
        newAppointment.setQueue(queue);
        newAppointment.setStudent(student);
        newAppointment.setNumber(newNumber);
        Appointment newApp = appointmentRepository.save(newAppointment);
        AppointmentReceiveDTO response = new AppointmentReceiveDTO();
        response.setStudent(student);
        response.setNumber(newApp.getNumber());
        response.setPassed(false);

        return ResponseEntity.ok(response);
    }

    public int getAvrWaitingTimeForTeacher(Long teacherId) {
        // Получаем все записи преподавателя, отсортированные по времени
        List<LeaveTime> records = leaveTimeRepository.findByTeacherIdOrderByTimeAsc(teacherId);

        // Группируем записи по queueId
        Map<Long, List<LeaveTime>> groupedByQueue = records.stream()
                .collect(Collectors.groupingBy(LeaveTime::getQueueId));

        List<Integer> timeDifferences = new ArrayList<>();

        // Для каждой группы записей с одинаковым queueId вычисляем разницы
        for (List<LeaveTime> queueRecords : groupedByQueue.values()) {
            if (queueRecords.size() < 2) continue; // Нужно минимум 2 записи для вычисления разницы

            // Сортируем на случай, если группировка не сохранила порядок
            queueRecords.sort(Comparator.comparing(LeaveTime::getTime));

            // Вычисляем разницы между соседними записями
            for (int i = 1; i < queueRecords.size(); i++) {
                long diffInMinutes = Duration.between(
                        queueRecords.get(i-1).getTime(),
                        queueRecords.get(i).getTime()
                ).toMinutes();
                timeDifferences.add((int) diffInMinutes);
            }
        }
        double average = timeDifferences.stream()
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0.0);

        return (int) Math.round(average);
    }

    @GetMapping("/student/estimate-waiting-time/{queueId}")
    public int estimateWaitingTime(@PathVariable Long queueId){
        Optional<User> ou = userRepository.findByUsername(getLoggedInUserDetails().getUsername());
        User student = ou.get();
        Optional<Queue> oq = Optional.ofNullable(queueRepository.findById(queueId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Queue not found with id: " + queueId
                )));
        Queue queue = oq.get();
        int position = appointmentRepository.countPeopleBeforeStudentInQueue(queueId, student.getId());
        int avrTime = getAvrWaitingTimeForTeacher(queue.getTeacher().getId());
        return avrTime*position;
    }
}
