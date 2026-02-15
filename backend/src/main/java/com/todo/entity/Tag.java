package com.todo.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

/**
 * 标签实体
 */
@Data
@Document(collection = "tags")
public class Tag {
    @Id
    private String id;
    
    private String name;
    
    private String color;
    
    @Indexed
    private String userId;
    
    private LocalDateTime createdAt;
}
