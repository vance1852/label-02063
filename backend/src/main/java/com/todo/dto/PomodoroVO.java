package com.todo.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PomodoroVO {
    private String id;
    private String todoId;
    private String todoTitle;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer workDuration;
    private Integer actualDuration;
    private String status;
    private String type;
    private LocalDateTime createdAt;
}
