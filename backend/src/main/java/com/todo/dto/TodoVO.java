package com.todo.dto;

import com.todo.entity.Tag;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class TodoVO {
    private String id;
    private String title;
    private String description;
    private String status;
    private String priority;
    private LocalDate dueDate;
    private List<Tag> tags;
    private String repeatType;
    private Boolean deleted;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
    private LocalDateTime updatedAt;
    private Boolean overdue;
    private Boolean dueSoon;
}
