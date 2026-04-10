package com.todo.repository;

import com.todo.entity.Pomodoro;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PomodoroRepository extends MongoRepository<Pomodoro, String> {

    List<Pomodoro> findByUserIdOrderByStartTimeDesc(String userId);

    @Query("{'userId': ?0, 'startTime': {$gte: ?1, $lte: ?2}}")
    List<Pomodoro> findByUserIdAndStartTimeBetween(String userId, LocalDateTime start, LocalDateTime end);

    @Query("{'userId': ?0, 'status': ?1, 'startTime': {$gte: ?2, $lte: ?3}}")
    List<Pomodoro> findByUserIdAndStatusAndStartTimeBetween(String userId, String status, LocalDateTime start, LocalDateTime end);

    long countByUserIdAndStatusAndStartTimeBetween(String userId, String status, LocalDateTime start, LocalDateTime end);

    @Query(value = "{'userId': ?0, 'status': ?1, 'startTime': {$gte: ?2, $lte: ?3}}", count = true)
    long countCompletedByUserIdAndStartTimeBetween(String userId, String status, LocalDateTime start, LocalDateTime end);
}
