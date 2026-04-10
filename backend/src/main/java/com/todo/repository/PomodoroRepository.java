package com.todo.repository;

import com.todo.entity.Pomodoro;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import java.time.LocalDateTime;
import java.util.List;

public interface PomodoroRepository extends MongoRepository<Pomodoro, String> {
    Page<Pomodoro> findByUserIdOrderByStartTimeDesc(String userId, Pageable pageable);

    Page<Pomodoro> findByUserIdAndStartTimeBetween(String userId, LocalDateTime start, LocalDateTime end, Pageable pageable);

    @Query("{ 'userId' : ?0, 'startTime' : { $gte: ?1, $lt: ?2 }, 'status' : 'COMPLETED' }")
    List<Pomodoro> findCompletedPomodorosByUserIdAndDateRange(String userId, LocalDateTime start, LocalDateTime end);

    @Query(value = "{ 'userId' : ?0, 'status' : 'RUNNING' }", exists = true)
    boolean hasRunningPomodoro(String userId);
}
