package com.todo.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 每日小计实体
 */
@Data
@Document(collection = "daily_summaries")
@CompoundIndex(name = "user_date_idx", def = "{'userId': 1, 'summaryDate': 1}", unique = true)
public class DailySummary {
    @Id
    private String id;
    
    @Indexed
    private LocalDate summaryDate;
    
    /** 待办总数 */
    private Integer totalCount;
    
    /** 已完成数 */
    private Integer completedCount;
    
    /** 完成率 */
    private Double completionRate;
    
    /** 耗时Top3待办ID */
    private List<String> topTodoIds;
    
    /** 手动小结 */
    private String summary;
    
    @Indexed
    private String userId;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
}
