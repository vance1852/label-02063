package com.todo.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 待办事项实体
 */
@Data
@Document(collection = "todos")
@CompoundIndexes({
    @CompoundIndex(name = "user_status_idx", def = "{'userId': 1, 'status': 1}"),
    @CompoundIndex(name = "user_deleted_idx", def = "{'userId': 1, 'deleted': 1}"),
    @CompoundIndex(name = "user_priority_idx", def = "{'userId': 1, 'priority': 1}")
})
public class Todo {
    @Id
    private String id;
    
    private String title;
    
    private String description;
    
    /** 状态: NOT_STARTED, IN_PROGRESS, COMPLETED, CANCELLED */
    @Indexed
    private String status = "NOT_STARTED";
    
    /** 优先级: HIGH, MEDIUM, LOW */
    @Indexed
    private String priority = "MEDIUM";
    
    /** 截止日期 */
    @Indexed
    private LocalDate dueDate;
    
    /** 标签ID列表 */
    private List<String> tagIds;
    
    /** 重复类型: NONE, DAILY, WEEKLY, MONTHLY */
    private String repeatType = "NONE";
    
    /** 是否已删除(软删除) */
    private Boolean deleted = false;
    
    /** 删除时间 */
    private LocalDateTime deletedAt;
    
    /** 用户ID */
    @Indexed
    private String userId;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime completedAt;
    
    private LocalDateTime updatedAt;
}
