package com.todo.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

/**
 * 待办状态历史记录
 */
@Data
@Document(collection = "todo_histories")
public class TodoHistory {
    @Id
    private String id;
    
    @Indexed
    private String todoId;
    
    /** 修改的字段 */
    private String field;
    
    /** 旧值 */
    private String oldValue;
    
    /** 新值 */
    private String newValue;
    
    /** 修改时间 */
    private LocalDateTime changedAt;
    
    /** 操作用户ID */
    private String userId;
}
