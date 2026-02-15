package com.todo.repository;

import com.todo.entity.DailySummary;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 每日小计数据访问层
 */
@Repository
public interface DailySummaryRepository extends MongoRepository<DailySummary, String> {
    
    /** 按用户ID和日期查询 */
    Optional<DailySummary> findByUserIdAndSummaryDate(String userId, LocalDate summaryDate);
    
    /** 按用户ID和日期范围查询，按日期升序排列 */
    @Query("{ 'userId': ?0, 'summaryDate': { $gte: ?1, $lte: ?2 } }")
    List<DailySummary> findByUserIdAndSummaryDateBetweenOrderBySummaryDateAsc(String userId, LocalDate startDate, LocalDate endDate);
    
    /** 按用户ID查询所有小结 */
    List<DailySummary> findByUserIdOrderBySummaryDateAsc(String userId);
}
