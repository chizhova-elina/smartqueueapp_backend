package com.vkr.SmartQueueAppServer.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "`groups`")
public class Group {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", updatable = false, nullable = false)
    private Long id;
    @Column(nullable = false)
    private String name;
    @ManyToOne
    @JoinColumn(name = "group_leader_id", referencedColumnName = "id")
    private User groupLeader;
    public void quitGroupLeader(){
        groupLeader = null;
    }

    @ManyToMany
    @JoinTable(name = "group_members",
            joinColumns = {
                    @JoinColumn(name = "group_id", referencedColumnName = "id")
            },
            inverseJoinColumns = {
                    @JoinColumn(name = "student_id", referencedColumnName = "id")
            }

    )
    private Set<User> students = new HashSet<>();
    public void addStudent(User student){
        students.add(student);
    }
    public void excludeStudent(User student){
        students.remove(student);
    }

    @ManyToMany
    @JoinTable(name = "teachers_groups",
            joinColumns = {
                    @JoinColumn(name = "group_id", referencedColumnName = "id")
            },
            inverseJoinColumns = {
                    @JoinColumn(name = "teacher_id", referencedColumnName = "id")
            }

    )
    private Set<User> teachers = new HashSet<>();

    @JsonIgnore
    @OneToMany(mappedBy = "group")
    Set<TakenGroup> queues = new HashSet<>();
}
