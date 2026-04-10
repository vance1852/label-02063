package com.todo.repository;

import com.todo.entity.Pomodoro;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 番茄钟记录仓库
 */
@Repository
public interface PomodoroRepository extends MongoRepository<Pomodoro, String> {

    /**
     * 查找用户正在运行的番茄钟
     */
    Optional<Pomodoro> findByUserIdAndStatus(String userId, String status);

    /**
     * 查找用户在指定时间范围内的番茄钟记录
     */
    List<Pomodoro> findByUserIdAndStartTimeBetweenOrderByStartTimeDesc(
            String userId, LocalDateTime start, LocalDateTime end);

    /**
     * 分页查找用户的番茄钟记录
     */
    Page<Pomodoro> findByUserIdOrderByStartTimeDesc(String userId, Pageable pageable);

    /**
     * 查找用户在指定时间范围内的已完成番茄钟数量
     */
    long countByUserIdAndStatusAndStartTimeBetween(
            String userId, String status, LocalDateTime start, LocalDateTime end);

    /**
     * 查找用户在指定时间范围内的已完成番茄钟的总实际时长
     */
    List<Pomodoro> findByUserIdAndStatusAndStartTimeBetween(
            String userId, String status, LocalDateTime start, LocalDateTime end);
}
