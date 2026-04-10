package com.todo.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 番茄钟视图对象
 */
@Data
public class PomodoroVO {
    private String id;
    private String todoId;
    private String todoTitle;
    private String userId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer plannedDuration;
    private Integer actualDuration;
    private String status;
    private String type;
    private String name;
    private String interruptReason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
