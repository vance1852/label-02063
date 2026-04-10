package com.todo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class PomodoroStartRequest {
    private String todoId;

    @Min(value = 1, message = "工作时长不能小于1分钟")
    @Max(value = 120, message = "工作时长不能大于120分钟")
    private Integer workDuration = 25;

    @Min(value = 1, message = "休息时长不能小于1分钟")
    @Max(value = 60, message = "休息时长不能大于60分钟")
    private Integer breakDuration = 5;

    private String type = "WORK";
}
