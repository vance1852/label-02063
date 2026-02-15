package com.todo.repository;

import com.todo.entity.Todo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 待办事项数据访问层
 */
@Repository
public interface TodoRepository extends MongoRepository<Todo, String> {
    
    /** 按用户ID和删除状态分页查询 */
    Page<Todo> findByUserIdAndDeleted(String userId, boolean deleted, Pageable pageable);
    
    /** 按用户ID、删除状态和状态分页查询 */
    Page<Todo> findByUserIdAndDeletedAndStatus(String userId, boolean deleted, String status, Pageable pageable);
    
    /** 按用户ID、删除状态和多个状态分页查询 */
    Page<Todo> findByUserIdAndDeletedAndStatusIn(String userId, boolean deleted, List<String> statuses, Pageable pageable);
    
    /** 按用户ID、删除状态和优先级分页查询 */
    Page<Todo> findByUserIdAndDeletedAndPriority(String userId, boolean deleted, String priority, Pageable pageable);
    
    /** 按用户ID、删除状态和标签ID分页查询 */
    Page<Todo> findByUserIdAndDeletedAndTagIdsContaining(String userId, boolean deleted, String tagId, Pageable pageable);
    
    /** 按用户ID和截止日期查询 */
    List<Todo> findByUserIdAndDueDateBefore(String userId, LocalDate dueDate);
    
    /** 查询用户活跃的待办 */
    @Query("{'userId': ?0, 'deleted': false, 'status': {$ne: 'COMPLETED'}}")
    List<Todo> findActiveByUserId(String userId);
    
    /** 按用户ID、删除状态和创建时间范围查询 */
    List<Todo> findByUserIdAndDeletedAndCreatedAtBetween(String userId, boolean deleted, LocalDateTime start, LocalDateTime end);
    
    /** 按用户ID、删除状态和创建时间范围分页查询（用于导出） */
    @Query("{'userId': ?0, 'deleted': ?1, 'createdAt': {$gte: ?2, $lte: ?3}}")
    List<Todo> findByUserIdAndDeletedAndCreatedAtBetweenPaged(String userId, boolean deleted, LocalDateTime start, LocalDateTime end, Pageable pageable);
    
    /** 统计用户指定时间范围内的待办数量 */
    long countByUserIdAndDeletedAndCreatedAtBetween(String userId, boolean deleted, LocalDateTime start, LocalDateTime end);
    
    /** 统计用户指定时间范围内指定状态的待办数量 */
    long countByUserIdAndDeletedAndStatusAndCreatedAtBetween(String userId, boolean deleted, String status, LocalDateTime start, LocalDateTime end);
    
    /** 查询过期的回收站待办 */
    @Query("{'userId': ?0, 'deleted': true, 'deletedAt': {$lt: ?1}}")
    List<Todo> findExpiredTrash(String userId, LocalDateTime expireTime);
    
    /** 查询已完成的重复待办 */
    @Query("{'userId': ?0, 'repeatType': {$ne: 'NONE'}, 'status': 'COMPLETED', 'deleted': false}")
    List<Todo> findCompletedRepeatTodos(String userId);
    
    /** 统计用户的待办总数 */
    long countByUserId(String userId);
    
    /** 统计用户指定删除状态的待办数量 */
    long countByUserIdAndDeleted(String userId, boolean deleted);
}
