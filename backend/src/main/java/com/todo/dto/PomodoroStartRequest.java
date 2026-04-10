package com.todo.dto;

import lombok.Data;

@Data
public class PomodoroStartRequest {
    private String todoId;
    private Integer duration;
    private String type;
}
