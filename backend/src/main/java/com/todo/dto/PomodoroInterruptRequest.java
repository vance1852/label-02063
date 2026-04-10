package com.todo.dto;

import lombok.Data;

/**
 * 番茄钟中断请求DTO
 */
@Data
public class PomodoroInterruptRequest {

    /**
     * 中断原因
     */
    private String reason;
}
