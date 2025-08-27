package com.vkr.SmartQueueAppServer.repositories;

import com.vkr.SmartQueueAppServer.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Set<User> findAllByIdIn(Set<Long> ids);

    @Query("SELECT u FROM User u JOIN u.groups g WHERE g.id = :groupId")
    List<User> findByGroupId(@Param("groupId") Long groupId);

    @Query("SELECT u FROM User u WHERE CONCAT(u.surname, ' ', u.name) = :fullName")
    Optional<User> findByUsername(@Param("fullName") String fullName);

    @Query("SELECT u FROM User u " +
            "JOIN u.roles r " +
            "WHERE r.name = 'STUDENT' " +
            "AND CONCAT(u.surname, ' ', u.name) LIKE :searchTerm%")
    List<User> findStudentsBySurnameOrNameStartingWith(@Param("searchTerm") String searchTerm);

    @Query("SELECT u FROM User u " +
            "JOIN u.roles r " +
            "WHERE r.name = 'TEACHER' " +
            "AND CONCAT(u.surname, ' ', u.name) LIKE :searchTerm%")
    List<User> findTeachersBySurnameOrNameStartingWith(@Param("searchTerm") String searchTerm);
}
